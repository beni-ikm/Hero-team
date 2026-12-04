package runtime.session.application;

public record LoginCommand(
        String email,
        String password
) {}
