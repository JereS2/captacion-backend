package cl.duoc.captacion.prospectos.exception;

/**
 * Error de una regla de negocio que Bean Validation no puede expresar,
 * como el dígito verificador del RUT. Se responde como 400 indicando el campo.
 */
public class ValidacionException extends RuntimeException {

    private final String campo;

    public ValidacionException(String campo, String message) {
        super(message);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
