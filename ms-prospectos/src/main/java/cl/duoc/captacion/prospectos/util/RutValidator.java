package cl.duoc.captacion.prospectos.util;

import java.util.regex.Pattern;

/**
 * Validación del RUT chileno con el algoritmo módulo 11 (mismo cálculo que hace la app Android).
 * Se multiplican los dígitos de derecha a izquierda por 2, 3, 4, 5, 6, 7 (y se repite),
 * se suman, y 11 - (suma % 11) da el dígito verificador: 11 -> 0, 10 -> K.
 */
public final class RutValidator {

    public static final String PATRON = "^\\d{7,8}-[\\dkK]$";

    private static final Pattern FORMATO = Pattern.compile(PATRON);

    private RutValidator() {
    }

    public static boolean esValido(String rut) {
        if (rut == null || !FORMATO.matcher(rut).matches()) {
            return false;
        }
        String[] partes = normalizar(rut).split("-");
        return calcularDv(partes[0]) == partes[1].charAt(0);
    }

    /** Deja el RUT en mayúsculas y sin espacios, para que "12345678-k" y "12345678-K" sean el mismo. */
    public static String normalizar(String rut) {
        return rut.trim().toUpperCase();
    }

    public static char calcularDv(String numero) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) {
            return '0';
        }
        if (resultado == 10) {
            return 'K';
        }
        return (char) ('0' + resultado);
    }
}
