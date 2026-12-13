package runtime.player.application;

public record CreatePlayerCommand(
        String pseudonym,
        String email,
        String password) {}
