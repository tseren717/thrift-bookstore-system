package mn.icsi486.thriftbookstore.core.domain;

public class IllegalTransitionException extends RuntimeException {
    public IllegalTransitionException(String message) {
        super(message);
    }
}
