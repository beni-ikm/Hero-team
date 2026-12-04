package runtime.session.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import runtime.session.api.dto.LoginRequest;
import runtime.session.application.LoginCommand;
import runtime.session.application.LoginUseCase;
import runtime.session.application.SessionOutput;
import runtime.session.domain.exception.InvalidCredentialsException;
import runtime.session.domain.exception.InvalidSessionRequirementException;
import runtime.shared.api.ApiException;

import java.util.Objects;

@Path("/sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {

    private final LoginUseCase loginUseCase;

    @Inject
    public SessionResource(LoginUseCase loginUseCase) {
        this.loginUseCase = Objects.requireNonNull(loginUseCase);
    }

    @POST
    public Response login(LoginRequest request) {
        if (request == null || request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new ApiException(400, "INVALID_REQUEST", "Missing required field");
        }

        try {
            SessionOutput output = loginUseCase.execute(
                    new LoginCommand(request.email(), request.password()));
            return Response.status(Response.Status.CREATED)
                    .entity(output)
                    .build();
        } catch (InvalidSessionRequirementException e) {
            throw new ApiException(400, "INVALID_REQUEST", e.getMessage());
        } catch (InvalidCredentialsException e) {
            throw new ApiException(401, "INVALID_CREDENTIALS", e.getMessage());
        }
    }
}
