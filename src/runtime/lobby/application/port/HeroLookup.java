package runtime.lobby.application.port;

import java.util.Optional;

public interface HeroLookup {

    Optional<HeroInfo> findById(String heroId);

    record HeroInfo(String id, String ownerId, String name) {}

}
