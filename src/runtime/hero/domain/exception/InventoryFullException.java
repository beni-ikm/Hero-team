package runtime.hero.domain.exception;

//H10
public class InventoryFullException extends HeroException {
    public InventoryFullException(int capacity) {
        super("INVENTORY_FULL", "The inventory is full (" + capacity + " items maximum).");
    }
}
