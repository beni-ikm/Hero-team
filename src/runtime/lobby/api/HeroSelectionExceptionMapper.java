package runtime.lobby.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.lobby.domain.exception.HeroSelectionException;
import runtime.shared.api.ApiError;

public class HeroSelectionExceptionMapper implements ExceptionMapper<HeroSelectionException> {

    @Override
    public Response toResponse(HeroSelectionException e) {
        int status = switch (e.code()) {
            case "FORBIDDEN" -> 403;
            case "HERO_NOT_FOUND", "PLAYER_NOT_IN_LOBBY" -> 404;
            case "HERO_IN_GAME" -> 409;
            default -> 400;
        };
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(e.code(), e.getMessage()))
                .build();
    }
}
