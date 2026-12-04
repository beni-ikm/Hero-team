package runtime.equipmentV2.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;

import java.util.List;

@Path("/equipement")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    private final ConsultEquipmentUseCase consultEquipmentUseCase;
    private final EquipmentResponseMapper responseMapper;

    public EquipmentResource(
            ConsultEquipmentUseCase consultEquipmentUseCase,
            EquipmentResponseMapper responseMapper
    ){
           this.consultEquipmentUseCase = consultEquipmentUseCase;
           this.responseMapper = responseMapper;
    }

    @GET
    public Response getCatalogue() {
        List<EquipmentResponse> body =
                consultEquipmentUseCase.execute().stream()
                        .map(responseMapper::toResponse)
                        .toList();
        return Response.ok(body).build();
    }


}
