package runtime.bestiary.domain;

import runtime.bestiary.domain.exception.InvalidCreatureDefinitionException;

import java.util.Locale;
import runtime.dice.DiceRoller;

import java.util.function.Function;

public enum BehaviorType {
    WEAKEST_HERO(dice -> new WeakestHeroBehavior()),
    STRONGEST_HERO(dice -> new StrongestHeroBehavior()),
    RANDOM_HERO(RandomHeroBehavior::new);

    private final Function<DiceRoller, CreatureBehavior> behaviorFactory;

    BehaviorType(Function<DiceRoller, CreatureBehavior> behaviorFactory) {
        this.behaviorFactory = behaviorFactory;
    }

    public CreatureBehavior createBehavior(DiceRoller dice) {
        return behaviorFactory.apply(dice);
    }

    public static BehaviorType fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new InvalidCreatureDefinitionException("Le type de comportement est obligatoire.");
        }
        try {
            return valueOf(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknownCode) {
            throw new InvalidCreatureDefinitionException("Comportement inconnu : " + code);
        }
    }
}
