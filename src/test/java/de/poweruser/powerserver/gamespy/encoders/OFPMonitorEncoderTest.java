package de.poweruser.powerserver.gamespy.encoders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import org.junit.jupiter.api.Test;

class OFPMonitorEncoderTest {

    @Test
    void writesIpv4ThenIpv6AfterTheHeader() throws Exception {
        List<InetSocketAddress> servers = new ArrayList<>(List.of(
            new InetSocketAddress(InetAddress.getByName("2001:db8::1"), 2347),
            new InetSocketAddress(InetAddress.getByName("192.0.2.10"), 2303)));
        byte[] data = new OFPMonitorEncoder().encode("Y3k7x1", "mMvAfBgK", servers);
        assertEquals("ffffffff" + "00000006" + "00000012"
            + "c000020a08ff"
            + "20010db8000000000000000000000001092b", HexFormat.of().formatHex(data));
    }

    @Test
    void writesOnlyTheHeaderForAnEmptyList() throws Exception {
        assertEquals("ffffffff0000000000000000", HexFormat.of().formatHex(new OFPMonitorEncoder().encode("Y3k7x1", "mMvAfBgK", null)));
    }
}
