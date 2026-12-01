package runtime.player.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import runtime.player.domain.exception.PlayerException;

public class PlayerExceptionMapper<E extends PlayerException> implements  ExceptionMapper<E>{

    final static int CODE = 400;
    final static String MSG = "INVALID_REQUEST";

    @Override
    public Response toResponse(E exception) {
        return buildErrorResponse(CODE, MSG, exception);
    }

    public record ErrorResponse(String error, String message){}

    protected Response buildErrorResponse(int httpStatus, String errorCode, E exception) {
        return Response.status(httpStatus)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(errorCode, exception.getMessage()))
                .build();
    }

}
