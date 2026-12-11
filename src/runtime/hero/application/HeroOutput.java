package runtime.hero.application;

import java.util.List;

public record HeroOutput (String id,
                          String playerId,
                          String name,
                          String speciesValue,
                          String heroClassValue,
                          int level,
                          int experience,
                          int currentHitPoints,
                          int maxHitPoints,
                          AbilityOutput strength,
                          AbilityOutput dexterity,
                          AbilityOutput constitution,
                          AbilityOutput intelligence,
                          AbilityOutput wisdom,
                          AbilityOutput charisma,
                          List<String> equipped,
                          List<String> inventory
                          ) {
    public record AbilityOutput(int score, int modifier) {}
}
