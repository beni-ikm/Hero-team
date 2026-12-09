package runtime.hero.domain.name;

import runtime.hero.domain.exception.EmptyHeroNameException;
import runtime.hero.domain.exception.HeroNameTooLongException;
import runtime.hero.domain.exception.HeroNameTooShortException;
import runtime.hero.domain.exception.InvalidHeroNameException;

import java.util.Objects;
import java.util.regex.Pattern;

public class Name {

    private String name;

    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 30;
    private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]+$");

    public Name(String name){

        if (name.isEmpty()) {
            throw new EmptyHeroNameException();
        }
        if (name == null) {
            throw new InvalidHeroNameException(name);
        }

        String normalizedName = name.trim();

        if (!hasValidFormat(normalizedName)) {
            throw new InvalidHeroNameException(normalizedName);
        }
        if (normalizedName.length() < MIN_LENGTH) {
            throw new HeroNameTooShortException(normalizedName);
        }
        if (normalizedName.length() > MAX_LENGTH) {
            throw new HeroNameTooLongException(normalizedName);
        }
        this.name = normalizedName;
    }

    public boolean hasValidFormat(String input) {
        return VALID_NAME_PATTERN.matcher(input).matches();
    }

    public String getName () {
        return name;
    }

    @Override
    public boolean equals (Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Name other = (Name) o;
        return name.equals(other.name);
    }

    @Override
    public int hashCode () {
        return Objects.hash(name);
    }

    @Override
    public String toString () {
        return name;
    }

}
