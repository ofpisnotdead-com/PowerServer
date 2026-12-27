package de.poweruser.powerserver.network;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.InputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.poweruser.powerserver.settings.Settings;

class PacketFilterTest {

    private PacketFilter filter;
    private InetAddress host;
    private long time;

    @BeforeEach
    void setUp(@TempDir Path dir) throws Exception {
        File file = dir.resolve("settings.cfg").toFile();
        Files.writeString(file.toPath(), "[General]\nmaximumSendViolations = 50\nallowedMinimumSendInterval = 250\n");
        Settings settings = new Settings(file);
        settings.load();
        this.filter = new PacketFilter(settings);
        this.host = InetAddress.getByName("192.0.2.10");
        this.time = System.currentTimeMillis();
    }

    @Test
    void floodIsRejectedAfterTheViolationLimit() {
        for(int i = 0; i < 51; i++) {
            assertTrue(this.filter.newIncoming(this.host, this.time + i));
        }
        assertFalse(this.filter.newIncoming(this.host, this.time + 51));
    }

    @Test
    void packetsAtTheAllowedIntervalAreNeverRejected() {
        for(int i = 0; i < 1000; i++) {
            assertTrue(this.filter.newIncoming(this.host, this.time + i * 250L));
        }
    }

    @Test
    void otherHostsDoNotResetTheCount() throws Exception {
        InetAddress other = InetAddress.getByName("192.0.2.11");
        for(int i = 0; i < 30; i++) {
            assertTrue(this.filter.newIncoming(this.host, this.time + i));
            assertTrue(this.filter.newIncoming(other, this.time + i * 300L));
        }
        for(int i = 30; i < 51; i++) {
            assertTrue(this.filter.newIncoming(this.host, this.time + i));
        }
        assertFalse(this.filter.newIncoming(this.host, this.time + 51));
    }

    @Test
    void heartbeatBurstFromTheCaptureIsNotRejected() throws Exception {
        for(String line: burst()) {
            String[] parts = line.split(" ");
            if(parts[1].equals("heartbeat")) {
                assertTrue(this.filter.newIncoming(this.host, this.time + Long.parseLong(parts[0])));
            }
        }
    }

    @Test
    void theSameBurstWouldBeRejectedIfItsAnswersCounted() throws Exception {
        boolean rejected = false;
        for(String line: burst()) {
            rejected |= !this.filter.newIncoming(this.host, this.time + Long.parseLong(line.split(" ")[0]));
        }
        assertTrue(rejected);
    }

    private static List<String> burst() throws Exception {
        try(InputStream in = PacketFilterTest.class.getResourceAsStream("/burst-2026-12-26.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.US_ASCII).lines().toList();
        }
    }
}
