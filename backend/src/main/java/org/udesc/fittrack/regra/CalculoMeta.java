package org.udesc.fittrack.regra;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CalculoMeta {

    private CalculoMeta() { }

    // (atual - inicial) / (alvo - inicial) * 100, entre 0 e 100
    public static BigDecimal percentual(BigDecimal inicial, BigDecimal alvo, BigDecimal atual) {
        BigDecimal total = alvo.subtract(inicial);
        if (total.signum() == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        BigDecimal pct = atual.subtract(inicial)
                .multiply(BigDecimal.valueOf(100))
                .divide(total, 1, RoundingMode.HALF_UP);
        if (pct.signum() < 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        if (pct.compareTo(BigDecimal.valueOf(100)) > 0) {
            return BigDecimal.valueOf(100).setScale(1);
        }
        return pct;
    }
}
