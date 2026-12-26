package de.poweruser.powerserver.gamespy.encoders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import org.junit.jupiter.api.Test;

class EncType2EncoderTest {

    @Test
    void encodesTheListLikeTheReferenceDecoderExpects() throws Exception {
        List<InetSocketAddress> servers = new ArrayList<>(List.of(
            new InetSocketAddress(InetAddress.getByName("192.0.2.10"), 2303),
            new InetSocketAddress(InetAddress.getByName("198.51.100.7"), 2347)));
        byte[] data = new EncType2Encoder().encode("Y3k7x1", "mMvAfBgK", servers);
        assertEquals("e4347e1d761e73674b8971ae68db68443abf5d447c1d78a6e35816ef", HexFormat.of().formatHex(data));
    }

    @Test
    void encodesAnEmptyList() throws Exception {
        byte[] data = new EncType2Encoder().encode("Y3k7x1", "mMvAfBgK", new ArrayList<>());
        assertEquals("e4347e1d761e73674b1517c50cb2fbde", HexFormat.of().formatHex(data));
    }

    @Test
    void skipsIpv6Servers() throws Exception {
        List<InetSocketAddress> servers = new ArrayList<>(List.of(
            new InetSocketAddress(InetAddress.getByName("2001:db8::1"), 2303)));
        byte[] data = new EncType2Encoder().encode("Y3k7x1", "mMvAfBgK", servers);
        assertEquals("e4347e1d761e73674b1517c50cb2fbde", HexFormat.of().formatHex(data));
    }
}
