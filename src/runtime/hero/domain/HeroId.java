package runtime.hero.domain;

import java.util.Objects;
import java.util.UUID;

public record HeroId(String value) {

    public HeroId {
        Objects.requireNonNull(value);
    }

    public static HeroId generate() {
        return new HeroId(UUID.randomUUID().toString());
    }

}
