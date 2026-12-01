package runtime.lobby.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.lobby.api.dto.LobbySummaryResponse;
import runtime.lobby.application.GetLobbyQuery;
import runtime.lobby.application.GetLobbyUseCase;
import runtime.lobby.application.LeaveLobbyCommand;
import runtime.lobby.application.LeaveLobbyUseCase;
import runtime.lobby.application.ListJoinableLobbiesUseCase;
import runtime.lobby.application.LobbyOutput;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

import java.util.List;

@Path("/lobbies")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyResource {

    private final LeaveLobbyUseCase leaveLobbyUseCase;
    private final ListJoinableLobbiesUseCase listJoinableLobbiesUseCase;
    private final GetLobbyUseCase getLobbyUseCase;
    private final LobbyResponseMapper responseMapper;
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public LobbyResource(
            LeaveLobbyUseCase leaveLobbyUseCase,
            ListJoinableLobbiesUseCase listJoinableLobbiesUseCase,
            GetLobbyUseCase getLobbyUseCase,
            LobbyResponseMapper responseMapper,
            TokenAuthenticator tokenAuthenticator) {
        this.leaveLobbyUseCase = leaveLobbyUseCase;
        this.listJoinableLobbiesUseCase = listJoinableLobbiesUseCase;
        this.getLobbyUseCase = getLobbyUseCase;
        this.responseMapper = responseMapper;
        this.tokenAuthenticator = tokenAuthenticator;
    }

    @GET
    public Response listJoinableLobbies(@Context HttpHeaders headers) {
        AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        List<LobbySummaryResponse> lobbies = listJoinableLobbiesUseCase.execute().stream()
                .map(responseMapper::toSummaryResponse)
                .toList();
        return Response.ok(lobbies).build();
    }

    @GET
    @Path("/{lobbyId}")
    public Response getLobby(
            @Context HttpHeaders headers,
            @PathParam("lobbyId") String lobbyId) {

        AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        LobbyOutput output = getLobbyUseCase.execute(new GetLobbyQuery(lobbyId));
        return Response.ok(responseMapper.toResponse(output)).build();
    }

    @DELETE
    @Path("/{lobbyId}/players/{playerId}")
    public Response leaveLobby(
            @Context HttpHeaders headers,
            @PathParam("lobbyId") String lobbyId,
            @PathParam("playerId") String playerId) {

        String requesterId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        leaveLobbyUseCase.execute(new LeaveLobbyCommand(requesterId, lobbyId, playerId));
        return Response.noContent().build();
    }
}
