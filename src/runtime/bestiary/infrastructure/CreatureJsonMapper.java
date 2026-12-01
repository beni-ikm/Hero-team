package runtime.bestiary.infrastructure;

import runtime.bestiary.domain.AttackDefinition;
import runtime.bestiary.domain.BehaviorType;
import runtime.bestiary.domain.CreatureDefinition;
import runtime.bestiary.domain.CreatureName;
import runtime.bestiary.domain.DamageDice;
import runtime.bestiary.domain.exception.BestiaryException;

import java.util.Arrays;
import java.util.Locale;

public class CreatureJsonMapper {

    public CreatureDefinition toDefinition(CreatureJson json) {
        try {
            return new CreatureDefinition(
                    new CreatureName(required(json.name(), "name")),
                    required(json.maxHitPoints(), "maxHitPoints"),
                    required(json.armorClass(), "armorClass"),
                    required(json.initiativeBonus(), "initiativeBonus"),
                    required(json.experiencePoints(), "experiencePoints"),
                    toAttack(required(json.attack(), "attack")),
                    toBehaviorType(required(json.behaviorType(), "behaviorType"))
            );
        } catch (BestiaryException invalidCreature) {
            throw new BestiaryLoadingException(
                    "Format de créature JSON invalide : " + invalidCreature.getMessage(), invalidCreature);
        }
    }

    private AttackDefinition toAttack(CreatureJson.AttackJson json) {
        return new AttackDefinition(
                required(json.name(), "attack.name"),
                required(json.bonus(), "attack.bonus"),
                DamageDice.parse(required(json.damageExpression(), "attack.damageExpression"))
        );
    }

    private BehaviorType toBehaviorType(String code) {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(BehaviorType.values())
                .filter(type -> type.name().equals(normalized))
                .findFirst()
                .orElseThrow(() -> new BestiaryLoadingException("Comportement inconnu : " + code));
    }

    private static <T> T required(T value, String property) {
        if (value == null) {
            throw new BestiaryLoadingException("Propriété manquante dans le JSON : " + property);
        }
        return value;
    }
}
