package runtime.equipmentV2;

import org.glassfish.jersey.server.ResourceConfig;
import runtime.equipmentV2.api.EquipmentNotFoundExceptionMapper;
import runtime.equipmentV2.api.EquipmentResource;
import runtime.equipmentV2.api.EquipmentResponseMapper;
import runtime.equipmentV2.application.ConsultEquipmentUseCase;
import runtime.equipmentV2.application.EquipmentOutPutMapper;
import runtime.equipmentV2.application.GetConsultEquipmentDetailUseCase;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.infrastructure.EquipmentSeed;
import runtime.equipmentV2.infrastructure.InMemoryEquipmentRepository;

public class EquipmentInstaller {

    private final EquipmentRepository equipmentRepository;


    public EquipmentInstaller() {
        this.equipmentRepository = new InMemoryEquipmentRepository(EquipmentSeed.items());
    }

    public void install(ResourceConfig resourceConfig){
        EquipmentOutPutMapper outPutMapper = new EquipmentOutPutMapper();
        ConsultEquipmentUseCase consultEquipmentUseCase = new ConsultEquipmentUseCase(
                        equipmentRepository,
                        outPutMapper);
        GetConsultEquipmentDetailUseCase getConsultEquipmentDetailUseCase = new GetConsultEquipmentDetailUseCase(
                        equipmentRepository,
                        outPutMapper);
        resourceConfig.register(
                new EquipmentResource(
                        consultEquipmentUseCase,
                        new EquipmentResponseMapper(),
                        getConsultEquipmentDetailUseCase));
        resourceConfig.register(new EquipmentNotFoundExceptionMapper());
    }
}
