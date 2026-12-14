package runtime.player.api;

import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;
import runtime.player.PlayerInstaller;
import runtime.player.domain.PasswordHasher;
import runtime.player.infrastructure.InMemoryPlayerRepository;
import runtime.player.infrastructure.PlayerPersistenceMapper;
import runtime.shared.api.TokenAuthenticator;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CreatePlayerResourceTest extends JerseyTest {

    private static final String BODY =
            "{\"pseudonym\":\"Thorin\",\"email\":\"thorin@test.ca\",\"password\":\"motdepasse1\"}";

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        PasswordHasher passwordHasher = mock(PasswordHasher.class);
        when(passwordHasher.hash(anyString())).thenReturn("hash-du-mot-de-passe");
        ResourceConfig resourceConfig = new ResourceConfig();
        new PlayerInstaller(new InMemoryPlayerRepository(new PlayerPersistenceMapper()), passwordHasher)
                .install(resourceConfig);
        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind((TokenAuthenticator) token -> Optional.empty()).to(TokenAuthenticator.class);
            }
        });
        return resourceConfig;
    }

    @Test
    void createAccount_withPlainJsonAndNoHeader_returns201WithLocation() {
        Response response = target("/players").request().post(Entity.json(BODY));

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getLocation().getPath()).startsWith("/players/");
    }

    @Test
    void createAccount_withEmailAlreadyUsedIgnoringCase_returns409() {
        target("/players").request().post(Entity.json(BODY));

        Response response = target("/players").request().post(Entity.json(
                "{\"pseudonym\":\"Gimli\",\"email\":\"THORIN@test.ca\",\"password\":\"motdepasse1\"}"));

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(response.readEntity(String.class)).contains("EMAIL_TAKEN");
    }

    @Test
    void createAccount_withPseudonymAlreadyUsedIgnoringCase_returns409() {
        target("/players").request().post(Entity.json(BODY));

        Response response = target("/players").request().post(Entity.json(
                "{\"pseudonym\":\"THORIN\",\"email\":\"gimli@test.ca\",\"password\":\"motdepasse1\"}"));

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(response.readEntity(String.class)).contains("PSEUDONYM_TAKEN");
    }
}
