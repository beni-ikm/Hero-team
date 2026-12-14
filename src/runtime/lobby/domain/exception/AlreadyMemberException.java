package runtime.lobby.domain.exception;

public class AlreadyMemberException extends LobbyException {
    public AlreadyMemberException() {
        super("ALREADY_MEMBER", "You are already a member of this lobby");
    }
}
