package de.poweruser.powerserver.main;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.InetAddress;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.poweruser.powerserver.exceptions.LocalServerHostException;
import de.poweruser.powerserver.games.GamesEnum;

class ServerHostTest {

    @ParameterizedTest
    @ValueSource(strings = { "127.0.0.1", "10.20.0.40", "172.16.0.1", "192.168.0.35", "169.254.1.1", "0.0.0.0" })
    void rejectsLocalAddresses(String address) {
        assertThrows(LocalServerHostException.class,
            () -> new ServerHost(InetAddress.getByName(address), GamesEnum.OPERATIONFLASHPOINT_RESISTANCE.getGame()));
    }
}
