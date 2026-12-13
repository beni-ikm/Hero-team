package runtime.hero.application;

import java.util.UUID;
import runtime.hero.application.AttackHeroCommand;
import runtime.hero.application.AttackHeroResult;
import runtime.hero.application.port.HeroRepository;
import runtime.hero.domain.Dice;
import runtime.hero.domain.Hero;
import runtime.hero.domain.LevelingPolicy;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroNotFoundException;
import runtime.hero.domain.exception.HeroOutOfCombatException;

public class AttackHeroUseCase {

    private final HeroRepository heroRepository;
    private final Dice dice;
    private final LevelingPolicy levelingPolicy;

    public AttackHeroUseCase(HeroRepository heroRepository, Dice dice, LevelingPolicy levelingPolicy) {
        this.heroRepository = heroRepository;
        this.dice = dice;
        this.levelingPolicy = levelingPolicy;
    }

    public AttackHeroResult execute(AttackHeroCommand command) {
        if (command.targetHeroId() == null || command.targetHeroId().isBlank()) {
            throw new HeroException(400, "INVALID_REQUEST", "targetHeroId is required.");
        }

        Hero attacker = fetchHero(command.attackerHeroId());
        if (!attacker.isOwnedBy(command.playerId())) {
            throw new HeroForbiddenException();
        }
        if (attacker.isDefeated()) {
            throw new HeroOutOfCombatException("Attacker hero is defeated.");
        }

        Hero target = fetchHero(command.targetHeroId());
        if (target.isDefeated()) {
            throw new HeroOutOfCombatException("Target hero is already defeated.");
        }

        int damage = attacker.rollAttackDamage(dice, levelingPolicy);
        target.receiveDamage(damage, levelingPolicy);

        boolean defeated = target.isDefeated();
        int xpGained = defeated ? 50 : 15;
        attacker.gainXp(xpGained, levelingPolicy);

        heroRepository.save(attacker);
        heroRepository.save(target);
        int roll = dice != null ? dice.roll(20) : 10;
        int attackTotal = roll + Math.max(0, attacker.level() - 1);
        int targetArmorClass = 12;
        String outcome = defeated ? "CRITICAL_HIT" : "HIT";
        String gameState = defeated ? "FINISHED" : "IN_PROGRESS";

        return new AttackHeroResult(
                attacker.uuid().toString(),
                target.uuid().toString(),
                roll,
                attackTotal,
                targetArmorClass,
                outcome,
                damage,
                new AttackHeroResult.HitPointsOutput(target.hp(), target.maxHp()),
                defeated,
                xpGained,
                null,
                gameState
        );
    }

    private Hero fetchHero(String rawId) {
        try {
            Hero hero = heroRepository.fetch(UUID.fromString(rawId));
            if (hero == null) {
                throw new HeroNotFoundException();
            }
            return hero;
        } catch (IllegalArgumentException e) {
            throw new HeroException(400, "INVALID_REQUEST", "Invalid hero id.");
        }
    }
}