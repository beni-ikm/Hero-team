package runtime.hero.domain.exception;

public class EquipmentNotFoundException extends HeroException {
    public EquipmentNotFoundException(String equipmentId) {
        super(404, "EQUIPMENT_NOT_FOUND", "Equipment not found: " + equipmentId);
    }
}
