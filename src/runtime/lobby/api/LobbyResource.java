package runtime.lobby.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import runtime.lobby.api.dto.LobbySummaryResponse;
import runtime.lobby.api.dto.SelectHeroRequest;
import runtime.lobby.application.*;
import runtime.shared.api.AuthExtractor;
import runtime.shared.api.TokenAuthenticator;

import java.net.URI;
import java.util.List;

@Path("/lobbies")
@Produces(MediaType.APPLICATION_JSON)
public class LobbyResource {

    private final CreateLobbyUseCase createLobbyUseCase;
    private final LeaveLobbyUseCase leaveLobbyUseCase;
    private final ListJoinableLobbiesUseCase listJoinableLobbiesUseCase;
    private final GetLobbyUseCase getLobbyUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final SelectHeroUseCase selectHeroUseCase;
    private final LobbyResponseMapper responseMapper;
    private final TokenAuthenticator tokenAuthenticator;

    @Inject
    public LobbyResource(
            CreateLobbyUseCase createLobbyUseCase,
            LeaveLobbyUseCase leaveLobbyUseCase,
            ListJoinableLobbiesUseCase listJoinableLobbiesUseCase,
            GetLobbyUseCase getLobbyUseCase,
            JoinLobbyUseCase joinLobbyUseCase,
            SelectHeroUseCase selectHeroUseCase,
            LobbyResponseMapper responseMapper,
            TokenAuthenticator tokenAuthenticator) {
        this.createLobbyUseCase = createLobbyUseCase;
        this.leaveLobbyUseCase = leaveLobbyUseCase;
        this.listJoinableLobbiesUseCase = listJoinableLobbiesUseCase;
        this.getLobbyUseCase = getLobbyUseCase;
        this.joinLobbyUseCase = joinLobbyUseCase;
        this.selectHeroUseCase = selectHeroUseCase;
        this.responseMapper = responseMapper;
        this.tokenAuthenticator = tokenAuthenticator;
    }

    @POST
    public Response createLobby(
            @Context HttpHeaders headers,
            @Context UriInfo uriInfo) {
        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        LobbyOutput output = createLobbyUseCase.execute(new CreateLobbyCommand(playerId));
        URI location = uriInfo.getAbsolutePathBuilder().path(output.id()).build();
        return Response.created(location).entity(responseMapper.toResponse(output)).build();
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

    @POST
    @Path("/{lobbyId}/players")
    public Response joinLobby(
            @Context HttpHeaders headers,
            @Context UriInfo uriInfo,
            @PathParam("lobbyId") String lobbyId) {

        String playerId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        LobbyOutput output = joinLobbyUseCase.execute(new JoinLobbyCommand(playerId, lobbyId));
        URI location = uriInfo.getAbsolutePathBuilder().path(playerId).build();
        return Response.created(location).entity(responseMapper.toResponse(output)).build();
    }

    @PUT
    @Path("/{lobbyId}/players/{playerId}/hero")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response selectHero(
            @Context HttpHeaders headers,
            @PathParam("lobbyId") String lobbyId,
            @PathParam("playerId") String playerId,
            SelectHeroRequest request) {

        String requesterId = AuthExtractor.requirePlayerId(headers, tokenAuthenticator);
        String heroId = request == null ? null : request.heroId();
        LobbyOutput output = selectHeroUseCase.execute(new SelectHeroCommand(requesterId, lobbyId, playerId, heroId));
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
