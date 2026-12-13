package runtime.player.api;

import runtime.player.api.dto.CreatePlayerRequest;
import runtime.player.application.CreatePlayerCommand;

public class CreatePlayerRequestMapper {

    public CreatePlayerCommand toCommand(CreatePlayerRequest request) {
        return new CreatePlayerCommand(request.pseudonym(), request.email(), request.password());
    }

}
