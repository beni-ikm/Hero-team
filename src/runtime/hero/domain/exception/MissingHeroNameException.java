package runtime.hero.domain.exception;

public class MissingHeroNameException extends RuntimeException {

    public MissingHeroNameException(String name){

        super("You have not yet given your hero a nameH");
    }

}
