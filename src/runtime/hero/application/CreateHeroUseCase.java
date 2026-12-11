package runtime.hero.application;

import jakarta.inject.Inject;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.exception.HeroNameTakenException;
import runtime.shared.api.ApiException;

public class CreateHeroUseCase {

    private final HeroFactory heroFactory;
    private final HeroRepository heroRepository;
    private final HeroOutputMapper outputMapper;

    @Inject
    public CreateHeroUseCase(HeroFactory heroFactory,
                             HeroRepository heroRepository,
                             HeroOutputMapper outputMapper) {
        this.heroFactory = heroFactory;
        this.heroRepository = heroRepository;
        this.outputMapper = outputMapper;
    }

    public synchronized HeroOutput execute(CreateHeroCommand command) {
        require(command.name(), "name");
        require(command.species(), "species");
        require(command.heroClass(), "heroClass");
        require(command.strength(), "strength");
        require(command.dexterity(), "dexterity");
        require(command.constitution(), "constitution");
        require(command.intelligence(), "intelligence");
        require(command.wisdom(), "wisdom");
        require(command.charisma(), "charisma");

        Hero hero = heroFactory.create(
                heroRepository.nextId(), command.playerId(), command.name(),
                command.species(), command.heroClass(),
                command.strength(), command.dexterity(), command.constitution(),
                command.intelligence(), command.wisdom(), command.charisma());
        String name = hero.getName().getName();
        if (heroRepository.existsByNameIgnoreCase(name)) {
            throw new HeroNameTakenException(name);
        }
        return outputMapper.toOutput(heroRepository.save(hero));
    }

    private static void require(Object value, String field) {
        if (value == null) {
            throw new ApiException(400, "INVALID_REQUEST", "Required input is empty : " + field + ".");
        }
    }

}
