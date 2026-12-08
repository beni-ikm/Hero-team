package runtime.game.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import runtime.game.application.GameOutput;
import runtime.game.application.StartGameCommand;
import runtime.game.application.StartGameUseCase;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

import java.net.URI;

@Path("/lobbies/{lobbyId}/game")
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {

    private final StartGameUseCase startGameUseCase;
    private final GameResponseMapper responseMapper;
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public GameResource(
            StartGameUseCase startGameUseCase,
            GameResponseMapper responseMapper,
            TokenAuthenticator tokenAuthenticator) {
        this.startGameUseCase = startGameUseCase;
        this.responseMapper = responseMapper;
        this.tokenAuthenticator = tokenAuthenticator;
    }

    @POST
    public Response startGame(
            @Context HttpHeaders headers,
            @PathParam("lobbyId") String lobbyId,
            @Context UriInfo uriInfo) {

        String requesterId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);

        GameOutput game = startGameUseCase.execute(new StartGameCommand(requesterId, lobbyId));

        URI location = uriInfo.getBaseUriBuilder().path("games").path(game.id()).build();
        return Response.created(location).entity(responseMapper.toResponse(game)).build();
    }
}
