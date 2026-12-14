package runtime.hero.domain.exception;

import runtime.shared.api.ApiException;

public class HeroException extends ApiException {

    public HeroException(int statusCode, String errorCode, String description) {
        super(statusCode, errorCode, description);
    }

    // Used by the equipment exceptions: super("INVENTORY_FULL", "...")
    public HeroException(String errorCode, String description) {
        super(400, errorCode, description);
    }

    // Used by HeroExceptionMapper and the tests
    public String code() {
        return errorCode();
    }
}