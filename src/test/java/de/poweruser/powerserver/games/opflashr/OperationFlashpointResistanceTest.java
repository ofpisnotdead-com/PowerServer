package de.poweruser.powerserver.games.opflashr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import de.poweruser.powerserver.games.GameBase;
import de.poweruser.powerserver.games.GamesEnum;
import de.poweruser.powerserver.main.MessageData;

class OperationFlashpointResistanceTest {

    private final GameBase ofp = GamesEnum.OPERATIONFLASHPOINT_RESISTANCE.getGame();

    private static String text(DatagramPacket packet) {
        return new String(packet.getData(), 0, packet.getLength());
    }

    @Test
    void usesTheGamespyNameAndKey() {
        assertEquals("opflashr", ofp.getGameName());
        assertEquals("Y3k7x1", ofp.getGamespyKey());
    }

    @Test
    void createsStatusQueries() {
        assertEquals("\\status\\", text(ofp.createStatusQuery(false)));
        assertEquals("\\info\\rules\\players\\", text(ofp.createStatusQuery(true)));
    }

    @Test
    void createsAHeartbeatBroadcastWithStateChange() throws Exception {
        MessageData data = new MessageData(new HashMap<>(Map.of("heartbeat", "2303", "gamename", "opflashr", "statechanged", "1")));
        InetSocketAddress server = new InetSocketAddress(InetAddress.getByName("192.0.2.10"), 2303);
        assertEquals("\\heartbeatbroadcast\\2303\\host\\192.0.2.10\\gamename\\opflashr\\statechanged\\1", text(ofp.createHeartbeatBroadcast(server, data)));
    }

    @Test
    void createsAHeartbeatBroadcastFromAQueryAnswer() throws Exception {
        MessageData data = new MessageData(new HashMap<>(Map.of("queryid", "1.1")));
        InetSocketAddress server = new InetSocketAddress(InetAddress.getByName("192.0.2.10"), 2303);
        assertEquals("\\heartbeatbroadcast\\2303\\host\\192.0.2.10\\gamename\\opflashr", text(ofp.createHeartbeatBroadcast(server, data)));
    }
}
