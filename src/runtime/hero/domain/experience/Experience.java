package runtime.hero.domain.experience;

import runtime.hero.domain.exception.NegativeCurrentExperienceException;
import runtime.hero.domain.exception.NegativeGainedExperienceException;
import runtime.hero.domain.exception.NegativeMaxExperienceException;

import java.util.Objects;

public class Experience {

    private int maxExperience;
    private int currentExperience;

    public Experience (int maxExperience, int currentExperience) {
        if (maxExperience < 0) {
            throw new NegativeMaxExperienceException();
        }
        if (currentExperience < 0) {
            throw new NegativeCurrentExperienceException();
        }
        this.maxExperience = maxExperience;
        this.currentExperience = currentExperience;
    }

    public Experience add(int gainedExperience) {
        if (gainedExperience < 0) {
            throw new NegativeGainedExperienceException();
        }
        return new Experience(maxExperience, currentExperience + gainedExperience);
    }

    public boolean hasReachedMax () {
        return ((maxExperience > 0) && (currentExperience >= maxExperience));
    }

    public int overflow () {
        return Math.max(0, currentExperience - maxExperience);
    }

    public int getMaxExperience () {
        return maxExperience;
    }

    public int getCurrentExperience () {
        return currentExperience;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Experience other = (Experience) o;
        return maxExperience == other.maxExperience
                && currentExperience == other.currentExperience;
    }

    @Override
    public int hashCode() {
        return Objects.hash(maxExperience, currentExperience);
    }

    @Override
    public String toString() {
        return currentExperience + "/" + maxExperience;
    }

}
