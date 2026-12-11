package runtime.hero.domain.level;

import runtime.hero.domain.exception.InvalidLevelException;
import runtime.hero.domain.experience.Experience;

import java.util.Objects;

public class Level {

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 5;

    private static final int[] XP_TO_NEXT_LEVEL = {
            300,   // Level 1 -> 2
            900,   // Level 2 -> 3
            2700,  // Level 3 -> 4
            6500,  // Level 4 -> 5
            0      // Level 5 (max)
    };

    private final int level;

    public Level (int level) {
        if (invalidLevel(level)) {
            throw new InvalidLevelException();
        }
        this.level = level;
    }

    public int getLevel () {
        return level;
    }

    public boolean isMaxLevel () {
        return level == MAX_LEVEL;
    }

    public int getRequiredExperienceForNextLevel () {
        return XP_TO_NEXT_LEVEL[level - 1];
    }

    public Level nextLevel () {
        if (isMaxLevel()) {
            return this;
        }
        return new Level(level + 1);
    }

    public Experience initialExperience() {
        return new Experience(getRequiredExperienceForNextLevel(), 0);
    }

    public boolean invalidLevel (int value) {
        if (value < MIN_LEVEL || value > MAX_LEVEL) {
            return true;
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Level other = (Level) o;
        return level == other.level;
    }

    @Override
    public int hashCode() {
        return Objects.hash(level);
    }

    @Override
    public String toString() {
        return String.valueOf(level);
    }

}
