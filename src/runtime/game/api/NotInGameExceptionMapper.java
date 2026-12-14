package runtime.game.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.game.domain.exception.NotInGameException;
import runtime.shared.api.ApiError;

public class NotInGameExceptionMapper implements ExceptionMapper<NotInGameException> {
    @Override
    public Response toResponse(NotInGameException e) {
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
