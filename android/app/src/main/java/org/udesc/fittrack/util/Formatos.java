package org.udesc.fittrack.util;

import android.content.Context;

import org.udesc.fittrack.R;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class Formatos {

    private static final Locale PT_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private Formatos() { }

    public static String data(LocalDate data) {
        return data == null ? "" : data.format(DATA);
    }

    public static LocalDate lerData(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String numero(Double valor, int casas) {
        if (valor == null) {
            return "—";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(PT_BR);
        nf.setMinimumFractionDigits(0);
        nf.setMaximumFractionDigits(casas);
        return nf.format(valor);
    }

    public static String numero(Double valor) {
        return numero(valor, 1);
    }

    public static Double lerNumero(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer lerInteiro(String texto) {
        Double d = lerNumero(texto);
        return d == null ? null : (int) Math.round(d);
    }

    public static String minutos(Context c, int minutos) {
        if (minutos < 60) {
            return c.getString(R.string.fmt_minutos, minutos);
        }
        return c.getString(R.string.fmt_horas_minutos, minutos / 60, minutos % 60);
    }

    public static String percentual(Double valor) {
        return numero(valor == null ? 0.0 : valor, 0) + " %";
    }

    // rótulos das enumerações da API
    public static String intensidade(Context c, String valor) {
        switch (valor == null ? "" : valor) {
            case "LEVE": return c.getString(R.string.intensidade_leve);
            case "MODERADA": return c.getString(R.string.intensidade_moderada);
            case "VIGOROSA": return c.getString(R.string.intensidade_vigorosa);
            default: return "";
        }
    }

    public static String statusTreino(Context c, String valor) {
        return "PLANEJADO".equals(valor) ? c.getString(R.string.status_planejado)
                : c.getString(R.string.status_realizado);
    }

    public static String statusMeta(Context c, String valor) {
        switch (valor == null ? "" : valor) {
            case "CONCLUIDA": return c.getString(R.string.status_concluida);
            case "CANCELADA": return c.getString(R.string.status_cancelada);
            default: return c.getString(R.string.status_ativa);
        }
    }

    public static String tipoMeta(Context c, String valor) {
        switch (valor == null ? "" : valor) {
            case "PESO": return c.getString(R.string.tipo_peso);
            case "FREQUENCIA": return c.getString(R.string.tipo_frequencia);
            case "DISTANCIA": return c.getString(R.string.tipo_distancia);
            case "CARGA": return c.getString(R.string.tipo_carga);
            case "TEMPO": return c.getString(R.string.tipo_tempo);
            default: return c.getString(R.string.tipo_personalizada);
        }
    }

}
