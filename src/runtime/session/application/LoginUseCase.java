package runtime.session.application;

import runtime.session.domain.Session;
import runtime.session.domain.SessionFactory;
import runtime.session.domain.SessionRepository;
import runtime.session.domain.exception.InvalidCredentialsException;
import runtime.session.domain.exception.InvalidSessionRequirementException;
import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.domain.partofsession.SessionPlayerId;

import java.util.Locale;
import java.util.Objects;

public class LoginUseCase {

    private final PlayerAuthenticator playerAuthenticator;
    private final SessionFactory sessionFactory;
    private final SessionRepository sessionRepository;
    private final SessionOutputMapper outputMapper;

    public LoginUseCase(
            PlayerAuthenticator playerAuthenticator,
            SessionFactory sessionFactory,
            SessionRepository sessionRepository,
            SessionOutputMapper outputMapper) {
        this.playerAuthenticator = Objects.requireNonNull(playerAuthenticator);
        this.sessionFactory = Objects.requireNonNull(sessionFactory);
        this.sessionRepository = Objects.requireNonNull(sessionRepository);
        this.outputMapper = Objects.requireNonNull(outputMapper);
    }

    public SessionOutput execute(LoginCommand command) {
        if(command == null || command.password() == null || command.password().isBlank()){
            throw new InvalidSessionRequirementException();
        }


        String normalizedEmail = command.email() == null ? null : command.email().trim().toLowerCase(Locale.ROOT);
        SessionEmail email = new SessionEmail(normalizedEmail);

        SessionPlayerId playerId = playerAuthenticator
                .authenticate(email, command.password())
                .orElseThrow(InvalidCredentialsException::new);

        Session session = sessionFactory.create(playerId, email);
        sessionRepository.save(session);

        return outputMapper.toOutput(session);
    }

}
