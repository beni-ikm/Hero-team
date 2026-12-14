package runtime.hero.application;

import runtime.hero.domain.Dice;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroId;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.equipment.Item;
import runtime.hero.domain.exception.HeroException;
import runtime.hero.domain.exception.HeroForbiddenException;
import runtime.hero.domain.exception.HeroOutOfCombatException;
import runtime.hero.domain.exception.InvalidTargetException;
import runtime.hero.domain.exception.TargetNotFoundException;
import runtime.hero.domain.exception.TargetNotInSameGameException;
import runtime.game.domain.Game;
import runtime.game.domain.GameRepository;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.player.domain.PlayerId;

import java.util.Objects;
import java.util.List;

public class AttackHeroUseCase {

    private final HeroRepository heroRepository;
    private final Dice dice;
    private final GameRepository gameRepository;
    private final LobbyRepository lobbyRepository;

    public AttackHeroUseCase(HeroRepository heroRepository, Dice dice) {
        this(heroRepository, dice, null, null);
    }

    public AttackHeroUseCase(
            HeroRepository heroRepository,
            Dice dice,
            GameRepository gameRepository,
            LobbyRepository lobbyRepository) {
        this.heroRepository = Objects.requireNonNull(heroRepository);
        this.dice = Objects.requireNonNull(dice);
        this.gameRepository = gameRepository;
        this.lobbyRepository = lobbyRepository;
    }

    public AttackHeroResult execute(AttackHeroCommand command) {
        if (command.targetHeroId() == null || command.targetHeroId().isBlank()) {
            throw new HeroException(400, "INVALID_REQUEST", "targetHeroId is required.");
        }

        Hero attacker = fetchHero(command.attackerHeroId());
        if (!attacker.isOwnedBy(new PlayerId(command.playerId()))) {
            throw new HeroForbiddenException();
        }
        Hero target = heroRepository.fetchById(new HeroId(command.targetHeroId()))
                .orElseThrow(() -> new TargetNotFoundException(command.targetHeroId()));
        if (attacker.equals(target)) {
            throw new InvalidTargetException();
        }
        if (attacker.isDefeated()) {
            throw new HeroOutOfCombatException("Attacker hero is defeated.");
        }

        Game game = null;
        if (gameRepository != null) {
            game = gameRepository.findActiveGameContaining(
                            new runtime.lobby.domain.partOfLobby.HeroId(attacker.getId().value()))
                    .orElseThrow(() -> new HeroException(
                            409, "HERO_NOT_IN_GAME", "Attacker is not in an active game."));
            Game targetGame = gameRepository.findActiveGameContaining(
                    new runtime.lobby.domain.partOfLobby.HeroId(target.getId().value())).orElse(null);
            if (targetGame == null || !targetGame.id().equals(game.id())) {
                throw new TargetNotInSameGameException();
            }
        }
        if (target.isDefeated()) {
            throw new HeroException(409, "TARGET_OUT_OF_COMBAT", "Target hero is already defeated.");
        }

        Item weapon = attacker.getWeapon().orElse(null);
        int abilityModifier = abilityModifier(attacker, weapon);
        WeaponDamage weaponDamage = weaponDamage(weapon);
        int naturalRoll = dice.roll(20);
        int attackTotal = naturalRoll + abilityModifier + 2;
        int targetArmorClass = target.armorClass();
        boolean critical = naturalRoll == 20;
        boolean hit = critical || (naturalRoll != 1 && attackTotal >= targetArmorClass);
        int damage = hit
                ? rollDamage(weaponDamage.diceCount() * (critical ? 2 : 1), weaponDamage.dieFaces())
                        + abilityModifier
                : 0;
        damage = Math.max(0, damage);

        if (hit) {
            target.takeDamage(damage);
        }
        boolean defeated = target.isDefeated();
        int xpGained = defeated ? 300 : 0;
        attacker.gainExperience(xpGained);
        boolean potionGained = defeated && attacker.hasInventorySpace();
        if (potionGained) {
            attacker.addToInventory(Item.HEALING_POTION);
        }

        heroRepository.save(attacker);
        heroRepository.save(target);

        int targetCurrentHitPoints = target.getHitPoints().getCurrentHealth();
        int targetMaxHitPoints = target.getHitPoints().getMaxHealth();
        String gameState = "IN_PROGRESS";
        if (defeated && game != null) {
            List<Hero> survivors = game.party().members().stream()
                    .map(member -> heroRepository.fetchById(new HeroId(member.heroId().value())).orElseThrow())
                    .filter(hero -> !hero.isDefeated())
                    .toList();
            if (survivors.size() == 1) {
                if (lobbyRepository == null) {
                    throw new IllegalStateException("Lobby repository is required to finish a game.");
                }
                game.finish(new runtime.lobby.domain.partOfLobby.HeroId(survivors.getFirst().getId().value()));
                game.party().members().forEach(member -> {
                    Hero memberHero = heroRepository.fetchById(new HeroId(member.heroId().value())).orElseThrow();
                    memberHero.restoreHitPoints();
                    heroRepository.save(memberHero);
                });
                Lobby lobby = lobbyRepository.fetchById(new LobbyId(game.lobbyId().value()));
                lobby.closeAfterGame();
                lobbyRepository.save(lobby);
                gameState = "FINISHED";
            }
        }
        if (gameRepository != null) {
            gameRepository.save(game);
        }

        return new AttackHeroResult(
                attacker.getId().value(),
                target.getId().value(),
                naturalRoll,
                attackTotal,
                targetArmorClass,
                critical ? "CRITICAL_HIT" : hit ? "HIT" : naturalRoll == 1 ? "CRITICAL_MISS" : "MISS",
                damage,
                new AttackHeroResult.HitPointsOutput(
                        targetCurrentHitPoints,
                        targetMaxHitPoints),
                defeated,
                xpGained,
                potionGained
                        ? new AttackHeroResult.ItemSummaryOutput(
                                Item.HEALING_POTION.catalogId(), Item.HEALING_POTION.displayName())
                        : null,
                gameState);
    }

    private int abilityModifier(Hero hero, Item weapon) {
        if (weapon == Item.DAGGER || weapon == Item.BOW) {
            return hero.getAbilities().getDexterity().getModifier();
        }
        return hero.getAbilities().getStrength().getModifier();
    }

    private WeaponDamage weaponDamage(Item weapon) {
        if (weapon == null || weapon == Item.DAGGER) {
            return new WeaponDamage(1, 4);
        }
        return switch (weapon) {
            case LONGSWORD, BOW -> new WeaponDamage(1, 8);
            case AXE -> new WeaponDamage(1, 10);
            case MACE, STAFF -> new WeaponDamage(1, 6);
            default -> new WeaponDamage(1, 4);
        };
    }

    private int rollDamage(int count, int faces) {
        int total = 0;
        for (int die = 0; die < count; die++) {
            total += dice.roll(faces);
        }
        return total;
    }

    private Hero fetchHero(String rawId) {
        return heroRepository.fetchById(new HeroId(rawId))
                .orElseThrow(() -> new runtime.hero.domain.exception.HeroNotFoundException(rawId));
    }

    private record WeaponDamage(int diceCount, int dieFaces) {}
}