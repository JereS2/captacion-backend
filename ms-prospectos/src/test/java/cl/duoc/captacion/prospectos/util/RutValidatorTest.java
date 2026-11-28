package cl.duoc.captacion.prospectos.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class RutValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"12345678-5", "20456789-1", "7654321-6", "10000013-K", "10000013-k", "10000004-0"})
    void rutConDigitoCorrecto_esValido(String rut) {
        assertThat(RutValidator.esValido(rut)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345678-9", "10000013-1", "10000004-K"})
    void rutConDigitoIncorrecto_noEsValido(String rut) {
        assertThat(RutValidator.esValido(rut)).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12.345.678-5", "123456-0", "123456789-0", "12345678"})
    void rutConFormatoIncorrecto_noEsValido(String rut) {
        assertThat(RutValidator.esValido(rut)).isFalse();
    }
}
