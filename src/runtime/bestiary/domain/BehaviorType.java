package runtime.bestiary.domain;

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
}
