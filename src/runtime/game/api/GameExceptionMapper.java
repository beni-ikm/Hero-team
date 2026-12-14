package runtime.game.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.game.domain.exception.GameException;
import runtime.shared.api.ApiError;

public class GameExceptionMapper implements ExceptionMapper<GameException> {

    private static final int UNPROCESSABLE_CONTENT = 422;

    @Override
    public Response toResponse(GameException e) {
        return Response.status(UNPROCESSABLE_CONTENT)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
