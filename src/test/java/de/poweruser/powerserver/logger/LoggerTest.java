package de.poweruser.powerserver.logger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoggerTest {

    @Test
    void writesEveryPassingLineToStdoutAndTheLogFile(@TempDir Path dir) throws Exception {
        File file = dir.resolve("server.log").toFile();
        new Logger(file).setLogLevel(LogLevel.NORMAL);
        PrintStream stdout = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            Logger.logStatic(LogLevel.NORMAL, "New server for game test");
            Logger.logStatic(LogLevel.HIGH, "Dumping servers to file");
        } finally {
            System.setOut(stdout);
        }
        assertTrue(captured.toString().contains("New server for game test"));
        assertFalse(captured.toString().contains("Dumping servers to file"));
        assertTrue(Files.readString(file.toPath()).contains("New server for game test"));
    }
}
