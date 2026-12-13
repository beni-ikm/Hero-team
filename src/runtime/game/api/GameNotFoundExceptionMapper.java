package runtime.game.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.game.domain.exception.GameNotFoundException;
import runtime.shared.api.ApiError;

public class GameNotFoundExceptionMapper implements ExceptionMapper<GameNotFoundException> {
    @Override
    public Response toResponse(GameNotFoundException e) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
