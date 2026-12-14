package runtime.lobby.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.lobby.domain.exception.LobbyNotFoundException;
import runtime.shared.api.ApiError;

public class LobbyNotFoundExceptionMapper implements ExceptionMapper<LobbyNotFoundException> {

    @Override
    public Response toResponse(LobbyNotFoundException e) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
