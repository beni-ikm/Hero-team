package runtime.hero.application;

//H10
public record AddItemToInventoryCommand(
        String playerId,
        String heroId,
        String item) {
}
