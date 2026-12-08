package runtime.lobby.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.lobby.domain.exception.NotHostException;
import runtime.shared.api.ApiError;

public class NotHostExceptionMapper implements ExceptionMapper<NotHostException> {

    @Override
    public Response toResponse(NotHostException e) {
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
