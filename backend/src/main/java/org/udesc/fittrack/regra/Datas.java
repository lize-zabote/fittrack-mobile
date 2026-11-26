package org.udesc.fittrack.regra;

import java.time.LocalDate;
import java.time.ZoneId;

public final class Datas {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private Datas() { }

    public static LocalDate hoje() {
        return LocalDate.now(FUSO);
    }
}
