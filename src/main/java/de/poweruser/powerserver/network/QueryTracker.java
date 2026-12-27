package de.poweruser.powerserver.network;

import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

public class QueryTracker {

    public static final long ANSWER_WINDOW = 5000L;
    private static final byte[] HEARTBEAT = "\\heartbeat".getBytes(StandardCharsets.US_ASCII);

    private final ConcurrentHashMap<SocketAddress, Long> sent = new ConcurrentHashMap<SocketAddress, Long>();

    public void querySent(SocketAddress server, long time) {
        this.sent.put(server, time);
    }

    public boolean isAnswer(SocketAddress sender, byte[] data, int length, long time) {
        Long queried = this.sent.get(sender);
        return queried != null && time - queried <= ANSWER_WINDOW && !startsWithHeartbeat(data, length);
    }

    public void removeExpired(long time) {
        this.sent.values().removeIf(queried -> time - queried > ANSWER_WINDOW);
    }

    private static boolean startsWithHeartbeat(byte[] data, int length) {
        if(length < HEARTBEAT.length) { return false; }
        for(int i = 0; i < HEARTBEAT.length; i++) {
            if(data[i] != HEARTBEAT[i]) { return false; }
        }
        return true;
    }
}
