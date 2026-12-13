package runtime.hero.domain.exception;

import runtime.shared.api.ApiException;

public class HeroException extends ApiException {

    public HeroException(int statusCode, String errorCode, String description) {
        super(statusCode, errorCode, description);
    }
}