package runtime.bestiary.domain;

import runtime.combat.Combatant;
import runtime.dice.DiceRoller;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class RandomHeroBehavior implements CreatureBehavior {
    private final DiceRoller dice;

    public RandomHeroBehavior(DiceRoller dice) {
        this.dice = Objects.requireNonNull(dice);
    }

    @Override
    public Optional<Combatant> chooseTarget(List<Combatant> candidates) {
        return ActiveHeroes.among(candidates).pickedWith(dice);
    }
}
