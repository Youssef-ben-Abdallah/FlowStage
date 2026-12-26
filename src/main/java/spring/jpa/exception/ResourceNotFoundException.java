package spring.jpa.exception;

/**
 * Exception levée lorsqu'une ressource métier (stage, étudiant, enseignant, etc.) est introuvable.
 */
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
