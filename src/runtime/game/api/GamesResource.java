package runtime.game.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.game.application.GameOutput;
import runtime.game.application.GetGameQuery;
import runtime.game.application.GetGameUseCase;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

@Path("/games")
@Produces(MediaType.APPLICATION_JSON)
public class GamesResource {

    private final GetGameUseCase getGameUseCase;
    private final GameResponseMapper responseMapper;
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public GamesResource(
            GetGameUseCase getGameUseCase,
            GameResponseMapper responseMapper,
            TokenAuthenticator tokenAuthenticator) {
        this.getGameUseCase = getGameUseCase;
        this.responseMapper = responseMapper;
        this.tokenAuthenticator = tokenAuthenticator;
    }

    @GET
    @Path("/{gameId}")
    public Response getGame(@Context HttpHeaders headers, @PathParam("gameId") String gameId) {
        String requesterId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        GameOutput game = getGameUseCase.execute(new GetGameQuery(requesterId, gameId));
        return Response.ok(responseMapper.toResponse(game)).build();
    }
}
