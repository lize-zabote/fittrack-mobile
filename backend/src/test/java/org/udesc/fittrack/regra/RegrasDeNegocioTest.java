package org.udesc.fittrack.regra;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RegrasDeNegocioTest {

    @Test
    void senhaExigeOitoCaracteresLetraENumero() {
        assertTrue(SenhaPolicy.valida("treino2026"));
        assertTrue(SenhaPolicy.valida("Ábaco123"));
        assertFalse(SenhaPolicy.valida("curta1"));
        assertFalse(SenhaPolicy.valida("somenteletras"));
        assertFalse(SenhaPolicy.valida("12345678"));
        assertFalse(SenhaPolicy.valida(null));
    }

    @Test
    void percentualDeMetaDeAumento() {
        // 40 -> 50 kg de carga, atual 45: 50 %
        assertEquals(new BigDecimal("50.0"), CalculoMeta.percentual(bd("40"), bd("50"), bd("45")));
    }

    @Test
    void percentualDeMetaDeReducao() {
        // perder peso: 68 -> 62, atual 65,3: 45 %
        assertEquals(new BigDecimal("45.0"), CalculoMeta.percentual(bd("68"), bd("62"), bd("65.3")));
    }

    @Test
    void percentualEhLimitadoDeZeroACem() {
        assertEquals(new BigDecimal("0.0"), CalculoMeta.percentual(bd("68"), bd("62"), bd("70")));
        assertEquals(new BigDecimal("100.0"), CalculoMeta.percentual(bd("68"), bd("62"), bd("60")));
        assertEquals(new BigDecimal("100.0"), CalculoMeta.percentual(bd("10"), bd("20"), bd("25")));
    }

    @Test
    void semanaVaiDeSegundaADomingo() {
        // 15/11/2026 é domingo
        Semana semana = Semana.de(LocalDate.of(2026, 11, 15));
        assertEquals(LocalDate.of(2026, 11, 9), semana.inicio());
        assertEquals(LocalDate.of(2026, 11, 15), semana.fim());
        // 9/11/2026 é segunda
        assertEquals(LocalDate.of(2026, 11, 9), Semana.de(LocalDate.of(2026, 11, 9)).inicio());
    }

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }
}
