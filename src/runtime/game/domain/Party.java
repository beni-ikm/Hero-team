package runtime.game.domain;

import runtime.game.domain.exception.InvalidPartySizeException;

import java.util.List;
import java.util.Objects;

public record Party(List<PartyMember> members) {

    private static final int MINIMUM_SIZE = 2;
    private static final int MAXIMUM_SIZE = 4;

    public Party {
        Objects.requireNonNull(members);
        if (members.size() < MINIMUM_SIZE || members.size() > MAXIMUM_SIZE) {
            throw new InvalidPartySizeException(MINIMUM_SIZE, MAXIMUM_SIZE);
        }
        members = List.copyOf(members);
    }
}
