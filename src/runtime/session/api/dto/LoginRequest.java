package runtime.session.api.dto;

public record LoginRequest(
        String email,
        String password) {
}
