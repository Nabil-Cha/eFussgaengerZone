package de.hda.fbi.efussgaengerzone.adapter;

import de.hda.fbi.efussgaengerzone.domain.usecase.abstractions.SecurePasswordValidator;
import jdk.jfr.Percentage;
import org.passay.*;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class SecurePasswordValidatorImpl implements SecurePasswordValidator {

    private static final PasswordValidator validator = new PasswordValidator(
            // length between 8 and 16 characters
            new LengthRule(8, 16),

            // at least one upper-case character
            new CharacterRule(EnglishCharacterData.UpperCase, 1),

            // at least one lower-case character
            new CharacterRule(EnglishCharacterData.LowerCase, 1),

            // at least one digit character
            new CharacterRule(EnglishCharacterData.Digit, 1),

            // some illegal sequences that will fail when >= 5 chars long
            // alphabetical is of the form 'abcde', numerical is '34567', qwery is 'asdfg'
            new IllegalSequenceRule(EnglishSequenceData.Alphabetical, 5, false),
            new IllegalSequenceRule(EnglishSequenceData.Numerical, 5, false),
            new IllegalSequenceRule(EnglishSequenceData.USQwerty, 5, false),

            // no whitespace
            new WhitespaceRule(),

            // no character appears 3 times in a row
            new RepeatCharactersRule(3)
    );

    @Override
    public boolean isPasswordSecure(String password) {
        RuleResult result = validator.validate(new PasswordData(password));
        return result.isValid();
    }
}
