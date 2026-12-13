package runtime.hero.application;

public record CreateHeroCommand (String playerId,
                                 String name,
                                 String species,
                                 String heroClass,
                                 Integer strength,
                                 Integer dexterity,
                                 Integer constitution,
                                 Integer intelligence,
                                 Integer wisdom,
                                 Integer charisma) {}
