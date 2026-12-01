package runtime.equipment;

import org.junit.Test;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;
import runtime.equipmentV2.application.EquipmentOutPutMapper;
import runtime.equipmentV2.application.EquipmentOutput;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;

import java.util.List;

public class ConsultEquipmentUseCaseTest {


    private final ConsultEquipmentUseCase useCase =
            new ConsultEquipmentUseCase(
                new InMemoryEquipmentRepository(EquipmentSeed.items()),
                    new EquipmentOutPutMapper());

    @Test
    private void equipmentContains_SixWeaponsTwoArmorOnePotion_isAccepted(){

        List<EquipmentOutput> items = useCase.execute();
    }



















}
