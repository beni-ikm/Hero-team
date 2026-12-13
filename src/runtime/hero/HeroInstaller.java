package runtime.hero;

import jakarta.inject.Singleton;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.hero.api.HeroExceptionMapper;
import runtime.hero.api.HeroResource;
import runtime.hero.application.AddItemToInventoryUseCase;
import runtime.hero.application.CreateHeroUseCase;
import runtime.hero.application.EquipItemUseCase;
import runtime.hero.application.GetHeroUseCase;
import runtime.hero.application.HeroOutputMapper;
import runtime.hero.application.ListHeroesUseCase;
import runtime.hero.application.UnequipItemUseCase;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.HeroRepository;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.shared.api.ApiExceptionMapper;

public class HeroInstaller {

    private final HeroRepository heroRepository;

    public HeroInstaller() {
        this(new InMemoryHeroRepository());
    }

    public HeroInstaller(HeroRepository heroRepository) {
        this.heroRepository = heroRepository;
    }

    public HeroRepository heroRepository() {
        return heroRepository;
    }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(HeroResource.class);
        resourceConfig.register(HeroExceptionMapper.class);
        resourceConfig.register(ApiExceptionMapper.class);

        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(heroRepository).to(HeroRepository.class);
                bind(HeroFactory.class).to(HeroFactory.class).in(Singleton.class);
                bind(HeroOutputMapper.class).to(HeroOutputMapper.class).in(Singleton.class);
                bind(CreateHeroUseCase.class).to(CreateHeroUseCase.class).in(Singleton.class);
                bind(GetHeroUseCase.class).to(GetHeroUseCase.class).in(Singleton.class);
                bind(EquipItemUseCase.class).to(EquipItemUseCase.class).in(Singleton.class);
                bind(UnequipItemUseCase.class).to(UnequipItemUseCase.class).in(Singleton.class);
                bind(AddItemToInventoryUseCase.class).to(AddItemToInventoryUseCase.class).in(Singleton.class);
                bind(ListHeroesUseCase.class).to(ListHeroesUseCase.class).in(Singleton.class);
            }
        });
    }

}
