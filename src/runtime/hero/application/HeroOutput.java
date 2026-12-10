package runtime.hero.application;

public record HeroOutput (String id,
                          String playerId,
                          String name,
                          int levelValue,
                          int experienceValue,
                          int strengthValue,
                          int dexterityValue,
                          int constitutionValue,
                          int intelligenceValue,
                          int wisdomValue,
                          int charismaValue,
                          String speciesValue,
                          String heroClassValue) {}
