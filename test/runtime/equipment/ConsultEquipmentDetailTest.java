package runtime.equipment;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.equipmentV2.api.EquipmentResource;
import runtime.equipmentV2.api.EquipmentResponse;
import runtime.equipmentV2.api.EquipmentResponseMapper;
import runtime.equipmentV2.application.*;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.domain.exception.EquipmentNotFoundException;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class ConsultEquipmentDetailTest {

    private ConsultEquipmentUseCase catalogueUseCase;
    private GetConsultEquipmentDetailUseCase detailUseCase;
    private EquipmentResource resource;

    @BeforeEach
    void setUp() {
        EquipmentRepository repository = new InMemoryEquipmentRepository(EquipmentSeed.items());
        EquipmentOutPutMapper outPutMapper = new EquipmentOutPutMapper();
        catalogueUseCase = new ConsultEquipmentUseCase(repository, outPutMapper);
        detailUseCase = new GetConsultEquipmentDetailUseCase(repository, outPutMapper);

        resource = new EquipmentResource(
                new ConsultEquipmentUseCase(repository, outPutMapper),
                new EquipmentResponseMapper(),
                new GetConsultEquipmentDetailUseCase(repository, outPutMapper));

    }
    @Test
    void equipment_showSameInformationAsCatalogue_isAccepted(){

        List<EquipmentOutput> catalogue = catalogueUseCase.execute();

        for (EquipmentOutput expectedFromCatalogue : catalogue){
            EquipmentOutput actual =
                    detailUseCase.execute(new GetConsultEquipmentDetailQuery(expectedFromCatalogue.id()));
            System.out.println("CATALOGUE: " + expectedFromCatalogue);
            System.out.println("DETAIL   : " + actual);
            System.out.println("==========================");
            assertEquals(expectedFromCatalogue, actual, "Mismatch for id " + expectedFromCatalogue.id());
        }
    }

    @Test
    void equipment_unknownId_isNotFound(){

        EquipmentNotFoundException ex = assertThrows(EquipmentNotFoundException.class,
        () -> detailUseCase.execute(new GetConsultEquipmentDetailQuery("unknown-id")));

        System.out.println("EXCEPTION: " + ex);
        System.out.println("MESSAGE  : " + ex.getMessage());
    }

    @Test
    void getEquipment_200http_isAccepted(){
        Response response = resource.getEquipment("chain-mail");
        System.out.println("STATUS: " + response.getStatus());
        assertEquals(200, response.getStatus());
    }
    @Test
    void getEquipment_sameEquipement_isAccepted(){
        EquipmentResponse expected = new EquipmentResponse.Armor(
                "chain-mail", "Armure de mailles", "ARMOR", "HEAVY", 16, null);
        Response response = resource.getEquipment("chain-mail");
        System.out.println("ENTITY: " + response.getEntity());
        assertEquals(expected, response.getEntity());

    }
}


