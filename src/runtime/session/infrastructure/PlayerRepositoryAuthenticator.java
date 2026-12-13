package runtime.session.infrastructure;

import runtime.player.domain.PasswordHasher;
import runtime.player.domain.Player;
import runtime.player.domain.PlayerEmail;
import runtime.player.domain.PlayerRepository;
import runtime.player.domain.exception.InvalidPlayerEmailException;
import runtime.session.application.PlayerAuthenticator;
import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.domain.partofsession.SessionPlayerId;

import java.util.Objects;
import java.util.Optional;

//le pont entre le package player et le package Session
public class PlayerRepositoryAuthenticator implements PlayerAuthenticator {

    private final PlayerRepository playerRepository;
    private final PasswordHasher passwordHasher;
    private final String dummyHash;

    public PlayerRepositoryAuthenticator(
            PlayerRepository playerRepository,
            PasswordHasher passwordHasher) {
        this.playerRepository = Objects.requireNonNull(playerRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.dummyHash = passwordHasher.hash("mot-de-passe-factice");
    }

    @Override
    public Optional<SessionPlayerId> authenticate(SessionEmail email, String rawPassword) {
        PlayerEmail playerEmail;
        try {
            playerEmail = new PlayerEmail(email.value());
        } catch (InvalidPlayerEmailException e) {
            return Optional.empty();
        }

        Optional<Player> playerOpt = playerRepository.findByEmail(playerEmail);
        if (playerOpt.isEmpty()) {
            // même coût Argon2 qu'un mauvais mot de passe
            passwordHasher.matches(rawPassword, dummyHash);
            return Optional.empty();
        }

        Player player = playerOpt.get();
        if (!player.playerPassword().matches(rawPassword, passwordHasher)) {
            return Optional.empty();
        }

        return Optional.of(new SessionPlayerId(player.playerId().value()));
    }
}

