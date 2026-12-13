package runtime.hero.application;

import runtime.hero.domain.Dice;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.hero.domain.exception.HeroOutOfCombatException;
import runtime.player.domain.PlayerId;

public class AttackHeroUseCase {

    private final HeroRepository heroRepository;
    private final Dice dice;

    public AttackHeroUseCase(HeroRepository heroRepository, Dice dice) {
        this.heroRepository = heroRepository;
        this.dice = dice;
    }

    public AttackHeroResult execute(AttackHeroCommand command) {
        if (command.targetHeroId() == null || command.targetHeroId().isBlank()) {
            throw new HeroException(400, "INVALID_REQUEST", "targetHeroId is required.");
        }

        Hero attacker = fetchHero(command.attackerHeroId());
        if (!attacker.isOwnedBy(new PlayerId(command.playerId()))) {
            throw new HeroForbiddenException();
        }
        if (attacker.isDefeated()) {
            throw new HeroOutOfCombatException("Attacker hero is defeated.");
        }

        Hero target = fetchHero(command.targetHeroId());
        if (target.isDefeated()) {
            throw new HeroOutOfCombatException("Target hero is already defeated.");
        }

        int attackLevel = attacker.getLevel().getLevel();
        int strengthModifier = attacker.getAbilities().getStrength().getModifier();
        int roll = dice != null ? dice.roll(20) : 10;
        int damage = Math.max(1, (dice != null ? dice.roll(6) : 3)
                + strengthModifier + (attackLevel - 1) * 2);

        target.takeDamage(damage);
        boolean defeated = target.isDefeated();
        int xpGained = defeated ? 50 : 15;
        attacker.gainExperience(xpGained);

        heroRepository.save(attacker);
        heroRepository.save(target);

        return new AttackHeroResult(
                attacker.getId().value(),
                target.getId().value(),
                roll,
                roll + Math.max(0, attackLevel - 1),
                12,
                defeated ? "CRITICAL_HIT" : "HIT",
                damage,
                new AttackHeroResult.HitPointsOutput(
                        target.getHitPoints().getCurrentHealth(),
                        target.getHitPoints().getMaxHealth()),
                defeated,
                xpGained,
                null,
                defeated ? "FINISHED" : "IN_PROGRESS");
    }

    private Hero fetchHero(String rawId) {
        return heroRepository.fetchById(new HeroId(rawId))
                .orElseThrow(() -> new HeroNotFoundException(rawId));
    }
}