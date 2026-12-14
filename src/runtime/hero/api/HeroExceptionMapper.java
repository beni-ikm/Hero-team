package runtime.hero.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.hero.domain.exception.HeroException;

public class HeroExceptionMapper implements ExceptionMapper<HeroException> {

    @Override
    public Response toResponse(HeroException e) {
        int status = switch (e.code()) {
            case "FORBIDDEN" -> 403;
            case "HERO_NOT_FOUND", "TARGET_NOT_FOUND", "EQUIPMENT_NOT_FOUND" -> 404;
            case "INVALID_HERO_NAME", "INVALID_ABILITY_SCORE", "ITEM_NOT_USABLE",
                    "EQUIPMENT_NOT_ALLOWED", "WRONG_EQUIPMENT_TYPE", "INVALID_TARGET" -> 422;
            case "HERO_NAME_TAKEN", "ITEM_NOT_IN_INVENTORY", "NOTHING_EQUIPPED",
                    "INVENTORY_FULL", "HERO_OUT_OF_COMBAT", "HERO_NOT_IN_GAME",
                    "TARGET_NOT_IN_SAME_GAME", "TARGET_OUT_OF_COMBAT" -> 409;
            default -> e.statusCode();
        };
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(e.code(), e.getMessage()))
                .build();
    }

    public record ErrorResponse(String error, String message) {}

}
