package runtime.player.infrastructure;

import org.junit.jupiter.api.Test;
import runtime.player.infrastructure.security.Argon2PasswordHasher;

import static com.google.common.truth.Truth.assertThat;

class Argon2PasswordHasherTest {

    private final Argon2PasswordHasher hasher = new Argon2PasswordHasher();

    @Test
    void hash_usesArgon2id() {
        assertThat(hasher.hash("motdepasse1")).startsWith("$argon2id$");
    }

    @Test
    void matches_acceptsTheRightPasswordOnly() {
        String hash = hasher.hash("motdepasse1");

        assertThat(hasher.matches("motdepasse1", hash)).isTrue();
        assertThat(hasher.matches("autrechose1", hash)).isFalse();
    }
}
