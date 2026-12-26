package de.poweruser.powerserver.network;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import de.poweruser.powerserver.settings.Settings;

class PacketFilterTest {

    @Test
    void knownBugNewEntriesAreEvictedSoFloodsAreNeverRejected(@TempDir Path dir) throws Exception {
        File file = dir.resolve("settings.cfg").toFile();
        Files.writeString(file.toPath(), "[General]\nmaximumSendViolations = 50\nallowedMinimumSendInterval = 250\n");
        Settings settings = new Settings(file);
        settings.load();
        PacketFilter filter = new PacketFilter(settings);
        InetAddress host = InetAddress.getByName("192.0.2.10");
        long time = 1_000_000L;
        for(int i = 0; i < 200; i++) {
            assertTrue(filter.newIncoming(host, time + i));
        }
    }
}
