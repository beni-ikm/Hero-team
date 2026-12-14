package runtime.session;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.player.domain.PasswordHasher;
import runtime.player.domain.PlayerRepository;
import runtime.session.api.SessionResource;
import runtime.session.application.LoginUseCase;
import runtime.session.application.SessionOutputMapper;
import runtime.session.domain.SessionFactory;
import runtime.session.domain.SessionRepository;
import runtime.session.domain.TokenGenerator;
import runtime.session.domain.TokenVerifier;
import runtime.session.infrastructure.InMemorySessionRepository;
import runtime.session.infrastructure.JwtTokenAuthenticator;
import runtime.session.infrastructure.JwtTokenService;
import runtime.session.infrastructure.PlayerRepositoryAuthenticator;
import runtime.session.infrastructure.SessionPersistenceMapper;
import runtime.shared.api.TokenAuthenticator;

import java.util.Objects;

public class SessionInstaller {

    private final JwtTokenService jwtTokenService;
    private final InMemorySessionRepository sessionRepository;
    private final LoginUseCase loginUseCase;

    public SessionInstaller(
            String jwtSecret,
            PlayerRepository playerRepository,
            PasswordHasher passwordHasher) {
        this.jwtTokenService = new JwtTokenService(jwtSecret);
        this.sessionRepository = new InMemorySessionRepository(new SessionPersistenceMapper());
        this.loginUseCase = new LoginUseCase(
                new PlayerRepositoryAuthenticator(playerRepository, passwordHasher),
                new SessionFactory(jwtTokenService),
                sessionRepository,
                new SessionOutputMapper());
    }

    public void install(ResourceConfig resourceConfig) {
        Objects.requireNonNull(resourceConfig, "resourceConfig must not be null");

        JwtTokenAuthenticator tokenAuthenticator = new JwtTokenAuthenticator(jwtTokenService);
        resourceConfig.register(SessionResource.class);
        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(jwtTokenService).to(TokenGenerator.class);
                bind(jwtTokenService).to(TokenVerifier.class);
                bind(sessionRepository).to(SessionRepository.class);
                bind(loginUseCase).to(LoginUseCase.class);
                bind(tokenAuthenticator).to(TokenAuthenticator.class);
            }
        });
    }
}
