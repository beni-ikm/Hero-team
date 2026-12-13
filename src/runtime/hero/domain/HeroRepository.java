package runtime.hero.domain; // or runtime.hero.application.port — match your existing file location

import java.util.UUID;

public interface HeroRepository {
    void save(Hero hero);

    Hero fetch(UUID uuid);

    boolean isNameTaken(String name);
}