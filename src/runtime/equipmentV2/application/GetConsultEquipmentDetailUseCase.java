package runtime.equipmentV2.application;

import runtime.equipmentV2.domain.Equipment;
import runtime.equipmentV2.domain.EquipmentRepository;
import runtime.equipmentV2.domain.exception.EquipmentNotFoundException;
import runtime.equipmentV2.domain.partofequipment.EquipmentId;

public class GetConsultEquipmentDetailUseCase {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentOutPutMapper outPutMapper;

    public GetConsultEquipmentDetailUseCase(
            EquipmentRepository equipmentRepository,
            EquipmentOutPutMapper outPutMapper) {
        this.equipmentRepository = equipmentRepository;
        this.outPutMapper = outPutMapper;
    }

    public EquipmentOutput execute(GetConsultEquipmentDetailQuery query){

        EquipmentId id = new EquipmentId(query.equipmentId());

        Equipment equipment = equipmentRepository.fetchById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));

        return outPutMapper.toOutput(equipment);
    }


}
