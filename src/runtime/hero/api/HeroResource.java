package runtime.hero.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.hero.api.dto.CreateHeroRequest;
import runtime.hero.application.CreateHeroCommand;
import runtime.hero.application.CreateHeroUseCase;
import runtime.hero.application.HeroOutput;
import runtime.shared.api.ApiException;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

import java.net.URI;

@Path("/heroes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HeroResource {

    private final CreateHeroUseCase createHeroUseCase;
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public HeroResource(CreateHeroUseCase createHeroUseCase, TokenAuthenticator tokenAuthenticator) {
        this.createHeroUseCase = createHeroUseCase;
        this.tokenAuthenticator = tokenAuthenticator;
    }

    @POST
    public Response createHero(@Context HttpHeaders headers, CreateHeroRequest request) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);

        if (request == null || request.abilities() == null) {
            throw new ApiException(400, "INVALID_REQUEST",
                    "The body of the request and 'abilities' are required.");
        }
        CreateHeroRequest.AbilitiesRequest a = request.abilities();

        HeroOutput hero = createHeroUseCase.execute(new CreateHeroCommand(
                playerId, request.name(), request.species(), request.heroClass(),
                a.strength(), a.dexterity(), a.constitution(),
                a.intelligence(), a.wisdom(), a.charisma()));

        return Response.created(URI.create("/heroes/" + hero.id())).entity(hero).build();
    }

}
