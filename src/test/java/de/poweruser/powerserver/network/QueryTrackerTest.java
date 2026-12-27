package de.poweruser.powerserver.network;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class QueryTrackerTest {

    private static final InetSocketAddress SERVER = new InetSocketAddress("192.0.2.10", 2303);
    private static final byte[] ANSWER = "\\gamename\\opflashr\\hostname\\Test\\final\\\\queryid\\1.1".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] HEARTBEAT = "\\heartbeat\\2303\\gamename\\opflashr\\statechanged\\1".getBytes(StandardCharsets.US_ASCII);

    private final QueryTracker tracker = new QueryTracker();

    @Test
    void answerFromTheQueriedSocketShortlyAfterTheQuery() {
        this.tracker.querySent(SERVER, 1000L);
        assertTrue(this.tracker.isAnswer(SERVER, ANSWER, ANSWER.length, 1000L + QueryTracker.ANSWER_WINDOW));
    }

    @Test
    void heartbeatsFromTheQueriedSocketAreNotAnswers() {
        this.tracker.querySent(SERVER, 1000L);
        assertFalse(this.tracker.isAnswer(SERVER, HEARTBEAT, HEARTBEAT.length, 1100L));
    }

    @Test
    void packetsFromAnotherPortOrUnqueriedServerAreNotAnswers() {
        this.tracker.querySent(SERVER, 1000L);
        assertFalse(this.tracker.isAnswer(new InetSocketAddress("192.0.2.10", 2304), ANSWER, ANSWER.length, 1100L));
        assertFalse(this.tracker.isAnswer(new InetSocketAddress("192.0.2.11", 2303), ANSWER, ANSWER.length, 1100L));
    }

    @Test
    void answersAfterTheWindowAreNotAnswers() {
        this.tracker.querySent(SERVER, 1000L);
        assertFalse(this.tracker.isAnswer(SERVER, ANSWER, ANSWER.length, 1001L + QueryTracker.ANSWER_WINDOW));
        this.tracker.removeExpired(1001L + QueryTracker.ANSWER_WINDOW);
        assertFalse(this.tracker.isAnswer(SERVER, ANSWER, ANSWER.length, 1000L));
    }
}
