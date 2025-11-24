package daw2a.gestioneventos.exception;

public class OrganizadorNoEncontradoException extends RuntimeException {
    public OrganizadorNoEncontradoException(Long id) {
        super("Organizador no encontrado con id=" + id);
    }
     public OrganizadorNoEncontradoException(String message) {
        super(message);
    }
}
