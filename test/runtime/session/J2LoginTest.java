package runtime.session;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import runtime.player.domain.PasswordHasher;
import runtime.player.domain.Player;
import runtime.player.domain.PlayerEmail;
import runtime.player.domain.PlayerId;
import runtime.player.domain.PlayerPassword;
import runtime.player.domain.PlayerPseudonym;
import runtime.player.infrastructure.InMemoryPlayerRepository;
import runtime.player.infrastructure.PlayerPersistenceMapper;
import runtime.player.infrastructure.security.Argon2PasswordHasher;
import runtime.session.api.SessionResource;
import runtime.session.api.dto.LoginRequest;
import runtime.session.application.LoginUseCase;
import runtime.session.application.SessionOutput;
import runtime.session.application.SessionOutputMapper;
import runtime.session.domain.SessionFactory;
import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.infrastructure.InMemorySessionRepository;
import runtime.session.infrastructure.JwtTokenAuthenticator;
import runtime.session.infrastructure.JwtTokenService;
import runtime.session.infrastructure.PlayerRepositoryAuthenticator;
import runtime.session.infrastructure.SessionPersistenceMapper;
import runtime.shared.api.ApiException;
import runtime.shared.api.AuthExtractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class J2LoginTest {

    private static final String SECRET = "une-cle-de-test-d-au-moins-32-caracteres";
    private static final String EMAIL = "aria@mail.com";
    private static final String PASSWORD = "dragon-2026";

    @Mock
    private HttpHeaders headers;

    private InMemoryPlayerRepository players;
    private SessionResource resource;
    private JwtTokenAuthenticator tokenAuthenticator;
    private Player aria;

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new Argon2PasswordHasher(1, 1024, 1);
        players = new InMemoryPlayerRepository(new PlayerPersistenceMapper());
        aria = new Player(
                PlayerId.generate(),
                new PlayerPseudonym("Aria"),
                new PlayerEmail(EMAIL),
                PlayerPassword.fromRawPassword(PASSWORD, hasher));
        players.save(aria);

        JwtTokenService jwt = new JwtTokenService(SECRET);
        tokenAuthenticator = new JwtTokenAuthenticator(jwt);
        resource = new SessionResource(new LoginUseCase(
                new PlayerRepositoryAuthenticator(players, hasher),
                new SessionFactory(jwt),
                new InMemorySessionRepository(new SessionPersistenceMapper()),
                new SessionOutputMapper()));
    }

    private SessionOutput login(String email) {
        Response response = resource.login(new LoginRequest(email, J2LoginTest.PASSWORD));
        assertEquals(201, response.getStatus());
        return (SessionOutput) response.getEntity();
    }

    private ApiException refused(String email, String password) {
        return assertThrows(ApiException.class,
                () -> resource.login(new LoginRequest(email, password)));
    }

    @Test
    void login_WithEmailAndPassword_isAccepted() {
        SessionOutput output = login(EMAIL);

        assertEquals(aria.playerId().value(), output.playerId());
        assertFalse(output.token().isBlank());
    }

    @Test
    void login_WithPseudonym_IsRefused() {
        ApiException error = refused("Aria", PASSWORD);

        assertEquals(401, error.statusCode());
        assertEquals("INVALID_CREDENTIALS", error.errorCode());
    }

    @ParameterizedTest
    @CsvSource({"ARIA@MAIL.COM", "ArIa@MaIl.CoM"})
    void login_EmailIgnoresCase_isAccepted(String email) {
        assertEquals(aria.playerId().value(), login(email).playerId());
    }

    @Test
    void login_UnknownEmailAndWrongPassword_GiveSameError() {
        ApiException wrongPassword = refused(EMAIL, "mauvais-mot-de-passe");
        ApiException unknownEmail = refused("inconnu@mail.com", PASSWORD);

        assertEquals(401, wrongPassword.statusCode());
        assertEquals(401, unknownEmail.statusCode());
        assertEquals("INVALID_CREDENTIALS", wrongPassword.errorCode());
        assertEquals("INVALID_CREDENTIALS", unknownEmail.errorCode());
        assertEquals(wrongPassword.getMessage(), unknownEmail.getMessage());
    }

    @Test
    void login_UnknownEmailStillVerifiesAHash_isRefused(@Mock PasswordHasher hasher) {
        when(hasher.hash(anyString())).thenReturn("faux-hachage");
        PlayerRepositoryAuthenticator authenticator =
                new PlayerRepositoryAuthenticator(players, hasher);

        assertFalse(authenticator
                .authenticate(new SessionEmail("inconnu@mail.com"), PASSWORD)
                .isPresent());
        verify(hasher).matches(PASSWORD, "faux-hachage");
    }

    @ParameterizedTest
    @CsvSource(value = {
            "NULL, dragon-2026",
            "'', dragon-2026",
            "aria@mail.com, NULL",
            "aria@mail.com, ''"
    }, nullValues = "NULL")
    void login_missingFieldIsInvalidRequest_isRefused(String email, String password) {
        ApiException error = refused(email, password);

        assertEquals(400, error.statusCode());
        assertEquals("INVALID_REQUEST", error.errorCode());
    }

    @Test
    void login_TokenIdentifiesPlayerOnEveryFollowingAction_isAccepted() {
        String token = login(EMAIL).token();
        when(headers.getHeaderString(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);

        for (int action = 0; action < 2; action++) {
            assertEquals(aria.playerId().value(), AuthExtractor.requirePlayerId(headers, tokenAuthenticator));
        }
    }

    @ParameterizedTest
    @CsvSource(value = {"NULL", "abc123", "Bearer abc123", "'Bearer '"}, nullValues = "NULL")
    void login_missingOrInvalidToken_IsRefused(String header) {
        when(headers.getHeaderString(HttpHeaders.AUTHORIZATION)).thenReturn(header);

        ApiException error = assertThrows(ApiException.class,
                () -> AuthExtractor.requirePlayerId(headers, tokenAuthenticator));

        assertEquals(401, error.statusCode());
        assertEquals("NOT_AUTHENTICATED", error.errorCode());
    }
}
