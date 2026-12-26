package de.poweruser.powerserver.main.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import de.poweruser.powerserver.games.GameBase;
import de.poweruser.powerserver.games.GamesEnum;
import de.poweruser.powerserver.games.GeneralDataKeysEnum;
import de.poweruser.powerserver.games.opflashr.DataKeyEnum;
import de.poweruser.powerserver.main.MessageData;
import de.poweruser.powerserver.main.QueryInfo;

class GamespyProtocol1ParserTest {

    private static GameBase ofp;

    @BeforeAll
    static void registerGames() {
        ofp = GamesEnum.OPERATIONFLASHPOINT_RESISTANCE.getGame();
    }

    private static MessageData parse(String message) throws ParserException {
        return new GamespyProtocol1Parser().parse(null, message);
    }

    private static InetSocketAddress address(String host, int port) throws Exception {
        return new InetSocketAddress(InetAddress.getByName(host), port);
    }

    @Test
    void parsesAHeartbeat() throws Exception {
        MessageData data = parse("\\heartbeat\\2303\\gamename\\opflashr\\statechanged\\1");
        assertTrue(data.isHeartBeat());
        assertTrue(data.hasStateChanged());
        assertFalse(data.isHeartBeatBroadcast());
        assertFalse(data.isQueryAnswer());
        assertSame(ofp, data.getGame());
        assertEquals(address("192.0.2.10", 2303), data.constructQuerySocketAddress(address("192.0.2.10", 51234)));
    }

    @Test
    void parsesAHeartbeatWithoutStateChange() throws Exception {
        MessageData data = parse("\\heartbeat\\2303\\gamename\\opflashr");
        assertTrue(data.isHeartBeat());
        assertFalse(data.hasStateChanged());
    }

    @Test
    void parsesAHeartbeatBroadcastFromAnotherMaster() throws Exception {
        MessageData data = parse("\\heartbeatbroadcast\\2303\\host\\198.51.100.7\\gamename\\opflashr\\statechanged\\1");
        assertTrue(data.isHeartBeatBroadcast());
        assertFalse(data.isHeartBeat());
        assertEquals(address("198.51.100.7", 2303), data.constructQuerySocketAddress(address("203.0.113.5", 27900)));
    }

    @Test
    void parsesAStatusAnswerPart() throws Exception {
        MessageData data = parse("\\gamename\\opflashr\\gamever\\1.99\\hostname\\Test\\hostport\\2302\\numplayers\\1\\maxplayers\\16"
            + "\\player_0\\Joe\\team_0\\West\\score_0\\3\\deaths_0\\1\\final\\\\queryid\\12.1");
        assertTrue(data.isQueryAnswer());
        assertEquals("Test", data.getData(DataKeyEnum.HOSTNAME));
        QueryInfo info = data.getQueryInfo();
        assertEquals(12, info.getId());
        assertEquals(1, info.getPart());
        assertTrue(info.isFinal());
        assertEquals(address("192.0.2.10", 2303), data.constructQuerySocketAddress(address("192.0.2.10", 2303)));
    }

    @Test
    void parsesANonFinalStatusAnswerPart() throws Exception {
        MessageData data = parse("\\hostname\\Test\\queryid\\12.2");
        QueryInfo info = data.getQueryInfo();
        assertEquals(2, info.getPart());
        assertFalse(info.isFinal());
        assertNull(data.getGame());
    }

    @Test
    void parsesAListRequest() throws Exception {
        MessageData data = parse("\\gamename\\opflashr\\enctype\\2\\validate\\wfirS2A7\\final\\\\list\\cmp\\gamename\\opflashr\\final\\");
        assertEquals("opflashr", data.getData(GeneralDataKeysEnum.GAMENAME));
        assertEquals("2", data.getData(GeneralDataKeysEnum.ENCTYPE));
        assertEquals("wfirS2A7", data.getData(GeneralDataKeysEnum.VALIDATE));
        assertTrue(data.containsKey(GeneralDataKeysEnum.FINAL));
        assertFalse(data.containsKey(GeneralDataKeysEnum.LIST));
    }

    @Test
    void rejectsAMessageWithoutBackslash() {
        assertThrows(ParserException.class, () -> parse("heartbeat 2303"));
    }

    @Test
    void rejectsAnUnknownGame() {
        assertThrows(ParserException.class, () -> parse("\\heartbeat\\2303\\gamename\\notagame"));
    }

    @Test
    void rejectsAnUnknownKeyOnceTheGameIsKnown() {
        assertThrows(ParserException.class, () -> parse("\\gamename\\opflashr\\heartbeat\\2303\\colour\\red"));
    }

    @Test
    void checksKeysSeenBeforeTheGameName() {
        assertThrows(ParserException.class, () -> parse("\\heartbeat\\80\\gamename\\opflashr"));
    }

    @Test
    void rejectsOutOfRangeValues() {
        assertThrows(ParserException.class, () -> parse("\\gamename\\opflashr\\numplayers\\129\\queryid\\1.1"));
        assertThrows(ParserException.class, () -> parse("\\gamename\\opflashr\\gstate\\15\\queryid\\1.1"));
    }

    @Test
    void acceptsPlayerSlotsUpTo30Only() throws Exception {
        parse("\\gamename\\opflashr\\player_30\\Joe\\queryid\\1.1");
        assertThrows(ParserException.class, () -> parse("\\gamename\\opflashr\\player_31\\Joe\\queryid\\1.1"));
    }

    @Test
    void acceptsAnyKeyWhenNoGameIsNamed() throws Exception {
        MessageData data = parse("\\colour\\red\\queryid\\3.1");
        assertTrue(data.isQueryAnswer());
    }
}
