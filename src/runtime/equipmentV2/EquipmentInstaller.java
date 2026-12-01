package runtime.equipmentV2;

import org.glassfish.jersey.server.ResourceConfig;
import runtime.equipmentV2.api.*;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;
import runtime.equipmentV2.application.EquipmentOutPutMapper;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;

public class EquipmentInstaller {

    private final EquipmentRepository equipmentRepository;


    public EquipmentInstaller() {
        this.equipmentRepository = new InMemoryEquipmentRepository(EquipmentSeed.items());
    }

    public void install(ResourceConfig resourceConfig){
        ConsultEquipmentUseCase consultEquipmentUseCase =
                new ConsultEquipmentUseCase(
                        equipmentRepository,
                        new EquipmentOutPutMapper());
        resourceConfig.register(
                new EquipmentResource(
                        consultEquipmentUseCase,
                        new EquipmentResponseMapper()));
    }
}
