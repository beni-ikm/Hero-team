package runtime.hero.api.dto;

public record CreateHeroRequest(String name,
                                String species,
                                String heroClass,
                                AbilitiesRequest abilities) {
    public record AbilitiesRequest(Integer strength,
                                   Integer dexterity,
                                   Integer constitution,
                                   Integer intelligence,
                                   Integer wisdom,
                                   Integer charisma) {}
}
