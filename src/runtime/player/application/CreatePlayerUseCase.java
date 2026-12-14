package runtime.player.application;

import runtime.player.domain.*;
import runtime.player.domain.exception.TakenPlayerEmailException;
import runtime.player.domain.exception.TakenPlayerPseudonymException;

public class CreatePlayerUseCase {

    private final PlayerRepository playerRepository;
    private final PlayerOutputMapper outputMapper;
    private final PasswordHasher passwordHasher;

    public CreatePlayerUseCase(
            PlayerRepository playerRepository,
            PlayerOutputMapper outputMapper,
            PasswordHasher passwordHasher) {

        this.playerRepository = playerRepository;
        this.outputMapper = outputMapper;
        this.passwordHasher = passwordHasher;

    }

    public synchronized PlayerOutput execute(CreatePlayerCommand command) {

        PlayerPseudonym pseudonym = new PlayerPseudonym(command.pseudonym());
        PlayerEmail email = new PlayerEmail(command.email());

        if (playerRepository.existsByPseudonym(pseudonym.value())) {
            throw new TakenPlayerPseudonymException();
        }
        if (playerRepository.existsByEmail(email.value())) {
            throw new TakenPlayerEmailException();
        }

        Player player = new Player(
                PlayerId.generate(),
                pseudonym,
                email,
                PlayerPassword.fromRawPassword(command.password(), passwordHasher));


        playerRepository.save(player);

        return outputMapper.toOutput(player);

    }

}
