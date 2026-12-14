package runtime.equipmentV2;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import runtime.equipmentV2.api.EquipmentResource;
import runtime.equipmentV2.api.EquipmentResponse;
import runtime.equipmentV2.api.EquipmentResponseMapper;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;
import runtime.equipmentV2.application.EquipmentOutPutMapper;
import runtime.equipmentV2.application.GetConsultEquipmentDetailUseCase;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentResourceTest {

    @Test
    @SuppressWarnings("unchecked")
    void catalogueReponse_200http_isAccepted() {
        EquipmentRepository repository = new InMemoryEquipmentRepository(EquipmentSeed.items());
        EquipmentOutPutMapper outPutMapper = new EquipmentOutPutMapper();

        ConsultEquipmentUseCase useCase = new ConsultEquipmentUseCase(repository, outPutMapper);
        GetConsultEquipmentDetailUseCase getConsultEquipmentDetailUseCase = new GetConsultEquipmentDetailUseCase(repository, outPutMapper);

        EquipmentResource resource = new EquipmentResource(
                useCase,
                new EquipmentResponseMapper(),
                getConsultEquipmentDetailUseCase);

        Response response = resource.getCatalogue();

        assertEquals(200, response.getStatus());
        List<EquipmentResponse> body = (List<EquipmentResponse>) response.getEntity();
        assertEquals(9, body.size());
    }
}
