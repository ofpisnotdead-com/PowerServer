package de.poweruser.powerserver.gamespy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.poweruser.powerserver.games.GamesEnum;

class GamespyValidationTest {

    @ParameterizedTest
    @CsvSource(delimiter = ' ', value = {
        "ABCDEF BASIC mMvAfBgK",
        "ABCDEF ADVANCED1 KVJfO4yO",
        "ABCDEF ADVANCED2 wfirS2A7",
        "ABCDEF OFPMONITOR wfirS2A7",
        "Q7rT2x ADVANCED2 ANpMQNfV",
        "Q7rT2x BASIC Weknd6/k",
        "!#$%&' ADVANCED2 gm60Vjnh",
        "!#$%&' BASIC 213fYUHQ",
        "~~~~~~ ADVANCED2 z/UNpAUN",
        "~~~~~~ BASIC lsZmk308"
    })
    void matchesTheGsmsalgReference(String challenge, EncType type, String validate) {
        assertEquals(validate, new GamespyValidation(challenge, "Y3k7x1", type).getValidationString());
    }

    @Test
    void verifiesAChallengeResponseWithTheGameKey() {
        GamespyValidation validation = new GamespyValidation("ABCDEF", "Y3k7x1", EncType.BASIC);
        assertTrue(validation.verifyChallengeResponse(GamesEnum.OPERATIONFLASHPOINT_RESISTANCE.getGame(), EncType.ADVANCED2, "wfirS2A7"));
    }

    @Test
    void rejectsAWrongChallengeResponse() {
        GamespyValidation validation = new GamespyValidation("ABCDEF", "Y3k7x1", EncType.BASIC);
        assertFalse(validation.verifyChallengeResponse(GamesEnum.OPERATIONFLASHPOINT_RESISTANCE.getGame(), EncType.ADVANCED2, "mMvAfBgK"));
    }

    @Test
    void createsPrintableSixCharacterChallenges() {
        for(int i = 0; i < 100; i++) {
            String challenge = GamespyValidation.createChallengeString();
            assertEquals(6, challenge.length());
            assertTrue(challenge.chars().allMatch(c -> c >= 0x21 && c < 0x7f), challenge);
        }
    }

    @Test
    void knownBugChallengesCanContainABackslash() {
        boolean found = false;
        for(int i = 0; i < 5000 && !found; i++) {
            found = GamespyValidation.createChallengeString().indexOf('\\') >= 0;
        }
        assertTrue(found);
    }
}
