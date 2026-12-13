package runtime.lobby.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.lobby.domain.exception.LobbyException;
import runtime.shared.api.ApiError;

public class LobbyExceptionMapper implements ExceptionMapper<LobbyException> {

    @Override
    public Response toResponse(LobbyException e) {
        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
