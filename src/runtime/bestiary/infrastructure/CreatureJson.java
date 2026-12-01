package runtime.bestiary.infrastructure;

public record CreatureJson(
        String name,
        Integer maxHitPoints,
        Integer armorClass,
        Integer initiativeBonus,
        Integer experiencePoints,
        AttackJson attack,
        String behaviorType
) {

    public record AttackJson(
            String name,
            Integer bonus,
            String damageExpression
    ) {}
}
