package spring.jpa.exception;

/**
 * Exception levée lorsqu'une règle métier n'est pas respectée (ex. doublon, dates invalides, etc.).
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
