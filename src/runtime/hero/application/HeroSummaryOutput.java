package runtime.hero.application;

public record HeroSummaryOutput(String id,
                                String name,
                                String species,
                                String heroClass,
                                int level) {
}
