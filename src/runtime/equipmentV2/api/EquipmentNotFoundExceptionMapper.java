package runtime.equipmentV2.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import org.aopalliance.reflect.Code;
import runtime.equipmentV2.domain.exception.EquipmentNotFoundException;

public class EquipmentNotFoundExceptionMapper implements ExceptionMapper<EquipmentNotFoundException> {

    final static int CODE = 404;
    final static String MSG = "EQUIPMENT_NOT_FOUND";

    public record ErrorResponse(String error, String description){}

    @Override
    public Response toResponse(EquipmentNotFoundException exception) {
        return Response.status(CODE)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(MSG, exception.getMessage()))
                .build();
    }
}
