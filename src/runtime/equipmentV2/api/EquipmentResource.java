package runtime.equipmentV2.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;
import runtime.equipmentV2.application.EquipmentOutput;
import runtime.equipmentV2.application.GetConsultEquipmentDetailQuery;
import runtime.equipmentV2.application.GetConsultEquipmentDetailUseCase;

import java.util.List;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {

    private final ConsultEquipmentUseCase consultEquipmentUseCase;
    private final EquipmentResponseMapper responseMapper;
    private final GetConsultEquipmentDetailUseCase getConsultEquipmentDetailUseCase;

    @Inject
    public EquipmentResource(
            ConsultEquipmentUseCase consultEquipmentUseCase,
            EquipmentResponseMapper responseMapper,
            GetConsultEquipmentDetailUseCase getConsultEquipmentDetailUseCase
    ){
           this.consultEquipmentUseCase = consultEquipmentUseCase;
           this.responseMapper = responseMapper;
           this.getConsultEquipmentDetailUseCase = getConsultEquipmentDetailUseCase;
    }

    @GET
    @Path("/equipment")
    public Response getCatalogue() {
        List<EquipmentResponse> body =
                consultEquipmentUseCase.execute().stream()
                        .map(responseMapper::toResponse)
                        .toList();
        return Response.ok(body).build();
    }


    @GET
    @Path("equipment/{equipmentId}")
    public Response getEquipment(
            @PathParam("equipmentId") String equipmentId){

        EquipmentOutput output = getConsultEquipmentDetailUseCase.execute(
                new GetConsultEquipmentDetailQuery(equipmentId));

        return Response.ok(responseMapper.toResponse(output)).build();
    }

}
