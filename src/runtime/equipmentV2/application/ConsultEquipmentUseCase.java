package runtime.equipmentV2.application;

import runtime.equipmentV2.domain.EquipmentRepository;

import java.util.List;

public class ConsultEquipmentUseCase {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentOutPutMapper outPutMapper;

    public ConsultEquipmentUseCase(
            EquipmentRepository equipmentRepository,
            EquipmentOutPutMapper outPutMapper){
        this.equipmentRepository = equipmentRepository;
        this.outPutMapper = outPutMapper;
    }

    public List<EquipmentOutput> execute() {
        return  equipmentRepository.findAll().stream()
                .map(outPutMapper::toOutput)
                .toList();
    }
}
