package de.hda.fbi.efussgaengerzone.adapter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurePasswordValidatorImplTest {

    private SecurePasswordValidatorImpl validator = new SecurePasswordValidatorImpl();

    @Test
    void testPassword1() {
        String password = "9.RuCPAK,pU@.-pT"; // 16 Zeichen lang
        // -> GÜLTIG

        assertTrue(validator.isPasswordSecure(password), "Password '9.RuCPAK,pU@.-pT' should be valid.");
    }

    @Test
    void testPassword2() {
        String password = "F%%5r3N~GxxxLp'"; // 15 Zeichen lang
        // - 3 aufeinanderfolgende Zeichen: 'xxx' -> FEHLER! (RepeatCharactersRule(3))
        // -> UNGÜLTIG

        assertFalse(validator.isPasswordSecure(password), "Password 'F%%5r3N~GxxxLp'' should be invalid due to 'xxx'.");
    }

    @Test
    void testPassword3() {
        String password = "pU@.-pT"; // 7 Zeichen
        // - Länge: 7 (zu kurz -> FEHLER)
        // -> UNGÜLTIG

        assertFalse(validator.isPasswordSecure(password), "Password 'pU@.-pT' should be invalid due to length.");
    }

    @Test
    void testPasswordWithIllegalAlphabeticalSequence() {
        String password = "abcdeFG1"; // 8 Zeichen
        // - Illegale Sequenzen: 'abcde' triggert IllegalSequenceRule(Alphabetical, 5, false) -> FEHLER!
        // -> UNGÜLTIG

        assertFalse(validator.isPasswordSecure(password), "Password 'abcdeFG1' should be invalid due to alphabetical sequence.");
    }

    @Test
    void testPasswordWithIllegalNumericalSequence() {
        String password = "12345ABC"; // 8 Zeichen
        // - Illegale Sequenzen: '12345' triggert IllegalSequenceRule(Numerical, 5, false) -> FEHLER!
        // -> UNGÜLTIG

        assertFalse(validator.isPasswordSecure(password), "Password '12345ABC' should be invalid due to numerical sequence.");
    }

    @Test
    void testPasswordWithIllegalQwertySequence() {
        String password = "yuiop123"; // 8 Zeichen
        // - Illegale Sequenzen: 'qwerty' triggert IllegalSequenceRule(USQwerty, 5, false) -> FEHLER!
        // -> UNGÜLTIG

        assertFalse(validator.isPasswordSecure(password), "Password 'yuiop123' should be invalid due to QWERTY sequence.");
    }
}