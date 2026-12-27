package de.poweruser.powerserver.network;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;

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
}
