package runtime.hero.domain.name;

import runtime.hero.domain.exception.InvalidHeroNameException;

import java.text.Normalizer;
import java.util.regex.Pattern;

public class Name {

    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 30;

    private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^\\p{L}[\\p{L} ]*\\p{L}$");

    private final String name;

    public Name(String name) {

        if (name == null) {
            throw new InvalidHeroNameException(name);
        }

        String normalized = Normalizer.normalize(name, Normalizer.Form.NFC);

        if (normalized.length() < MIN_LENGTH
                || normalized.length() > MAX_LENGTH
                || !VALID_NAME_PATTERN.matcher(normalized).matches()) {
            throw new InvalidHeroNameException(name);
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Name other && name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase(java.util.Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return  name;
    }

}
