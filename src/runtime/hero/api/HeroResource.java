package runtime.hero.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.hero.api.dto.CreateHeroRequest;
import runtime.hero.application.*;
import runtime.shared.api.ApiException;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

import java.net.URI;
import java.util.List;

@Path("/heroes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HeroResource {

    private final CreateHeroUseCase createHeroUseCase;
    //H2
    private final ListHeroesUseCase listHeroesUseCase;
    //H2
    //H3
    private final GetHeroUseCase getHeroUseCase;
    //H3
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public HeroResource(CreateHeroUseCase createHeroUseCase,
                        ListHeroesUseCase listHeroesUseCase,
                        GetHeroUseCase getHeroUseCase,
                        TokenAuthenticator tokenAuthenticator) {
        this.createHeroUseCase = createHeroUseCase;
        //H2
        this.listHeroesUseCase = listHeroesUseCase;
        //H2
        //H3
        this.getHeroUseCase = getHeroUseCase;
        //H3
        this.tokenAuthenticator = tokenAuthenticator;
    }

    //H2
    @GET
    public List<HeroSummaryOutput> listHeroes(@Context HttpHeaders headers) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        return listHeroesUseCase.execute(new ListHeroesCommand(playerId));
    }

    //H3
    @GET
    @Path("/{heroId}")
    public HeroOutput getHero(@Context HttpHeaders headers, @PathParam("heroId") String heroId) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        return getHeroUseCase.execute(new GetHeroCommand( playerId, heroId));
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
