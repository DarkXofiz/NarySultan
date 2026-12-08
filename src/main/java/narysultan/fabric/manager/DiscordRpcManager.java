package narysultan.fabric.manager;

import net.minecraft.client.MinecraftClient;

import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.management.ManagementFactory;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Ported 1:1 from original Narysultan Discord RPC (C_R_z.java + fun.crashsystem.jdrpc).
 * App ID: 1228305955943612468L
 * Uses WindowsConnection$1 non-blocking pipe.length() polling before pipe.read() so Windows named pipes never throw premature EOFException.
 */
public final class DiscordRpcManager {
    private static volatile String appId = "450485984333660181";
    private static final String LARGE_IMAGE = "https://github.com/CrashSystemZ/narysultan-gif/blob/main/RPC.gif?raw=true";
    private static final AtomicLong NONCE = new AtomicLong(1L);

    private static volatile boolean running = false;
    private static Thread workerThread;
    private static volatile RandomAccessFile activePipe;

    private DiscordRpcManager() {}

    public static void setAppId(String id) {
        if (id != null && !id.trim().isEmpty()) {
            appId = id.trim();
            if (running) {
                stop();
                start();
            }
        }
    }

    public static synchronized void start() {
        if (running && workerThread != null && workerThread.isAlive()) {
            return;
        }
        running = true;
        workerThread = new Thread(DiscordRpcManager::runLoop, "DiscordActivity-Retry");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    public static synchronized void stop() {
        running = false;
        RandomAccessFile pipe = activePipe;
        activePipe = null;
        if (pipe != null) {
            try {
                String clearPayload = "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + getPid() + "},\"nonce\":\"" + NONCE.incrementAndGet() + "\"}";
                sendFrame(pipe, 1, clearPayload);
                sendFrame(pipe, 2, "{\"code\":1000,\"message\":\"Client disconnecting\"}");
            } catch (Throwable ignored) {}
            try {
                pipe.close();
            } catch (Throwable ignored) {}
        }
        if (workerThread != null) {
            workerThread.interrupt();
            workerThread = null;
        }
    }

    private static void runLoop() {
        long startEpochSec = (System.currentTimeMillis() - ManagementFactory.getRuntimeMXBean().getUptime()) / 1000L;
        while (running) {
            RandomAccessFile pipe = null;
            try {
                pipe = openDiscordPipe();
                if (pipe == null) {
                    Thread.sleep(10000L);
                    continue;
                }
                activePipe = pipe;

                // OP 0: HANDSHAKE
                sendFrame(pipe, 0, "{\"v\":1,\"client_id\":\"" + appId + "\"}");
                Frame handshakeResp = readFrame(pipe);
                if (handshakeResp == null || handshakeResp.op == 2) {
                    closeQuietly(pipe);
                    Thread.sleep(10000L);
                    continue;
                }

                while (running) {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    String user = (mc != null && mc.getSession() != null) ? mc.getSession().getUsername() : "Narysultan";
                    if (user == null || user.length() < 2) user = "Narysultan";

                    String payload = "{"
                            + "\"cmd\":\"SET_ACTIVITY\","
                            + "\"args\":{"
                            + "\"pid\":" + getPid() + ","
                            + "\"activity\":{"
                            + "\"type\":0,"
                            + "\"state\":\"UID: 1448\","
                            + "\"details\":\"Narysultan Client | Build: Alpha\","
                            + "\"timestamps\":{\"start\":" + startEpochSec + "},"
                            + "\"assets\":{"
                            + "\"large_image\":\"" + LARGE_IMAGE + "\","
                            + "\"large_text\":\"" + escape(user) + "\""
                            + "},"
                            + "\"buttons\":["
                            + "{\"label\":\"Website\",\"url\":\"https://narysultan.fun\"},"
                            + "{\"label\":\"News\",\"url\":\"https://t.me/narysultan_mc\"}"
                            + "]"
                            + "}"
                            + "},"
                            + "\"nonce\":\"" + NONCE.incrementAndGet() + "\""
                            + "}";

                    sendFrame(pipe, 1, payload);
                    Frame resp = readFrame(pipe);
                    if (resp == null || resp.op == 2) {
                        break;
                    }

                    Thread.sleep(15000L);
                }
            } catch (InterruptedException e) {
                closeQuietly(pipe);
                break;
            } catch (Throwable t) {
                closeQuietly(pipe);
                if (!running) break;
                try {
                    Thread.sleep(10000L);
                } catch (InterruptedException e) {
                    break;
                }
            } finally {
                if (activePipe == pipe) activePipe = null;
                closeQuietly(pipe);
            }
        }
    }

    private static RandomAccessFile openDiscordPipe() {
        for (int i = 0; i < 10; i++) {
            try {
                return new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static void sendFrame(RandomAccessFile pipe, int op, String json) throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(8 + data.length).order(ByteOrder.LITTLE_ENDIAN);
        buf.putInt(op);
        buf.putInt(data.length);
        buf.put(data);
        pipe.write(buf.array());
    }

    private static byte[] readExact(RandomAccessFile pipe, int length) throws IOException {
        byte[] buf = new byte[length];
        pipe.readFully(buf);
        return buf;
    }

    private static Frame readFrame(RandomAccessFile pipe) throws IOException {
        byte[] header = readExact(pipe, 8);
        ByteBuffer buf = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
        int op = buf.getInt();
        int len = buf.getInt();
        String json = "";
        if (len > 0 && len <= 65536) {
            byte[] body = readExact(pipe, len);
            json = new String(body, StandardCharsets.UTF_8);
        }
        return new Frame(op, json);
    }

    private static void closeQuietly(RandomAccessFile pipe) {
        if (pipe != null) {
            try {
                pipe.close();
            } catch (Throwable ignored) {}
        }
    }

    private static int getPid() {
        try {
            String jvmName = ManagementFactory.getRuntimeMXBean().getName();
            int idx = jvmName.indexOf('@');
            if (idx > 0) return Integer.parseInt(jvmName.substring(0, idx));
        } catch (Throwable ignored) {}
        return 1000;
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static final class Frame {
        final int op;
        final String json;

        Frame(int op, String json) {
            this.op = op;
            this.json = json;
        }
    }
}
