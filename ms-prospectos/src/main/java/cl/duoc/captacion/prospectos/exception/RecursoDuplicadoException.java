package cl.duoc.captacion.prospectos.exception;

/** Se lanza cuando se intenta crear un recurso que ya existe (por ejemplo, un RUT repetido). */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String message) {
        super(message);
    }
}
