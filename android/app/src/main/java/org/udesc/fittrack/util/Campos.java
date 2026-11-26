package org.udesc.fittrack.util;

import com.google.android.material.textfield.TextInputLayout;

import org.udesc.fittrack.data.remote.ErroApi;

import java.util.Map;

public final class Campos {

    private Campos() { }

    public static String texto(TextInputLayout campo) {
        return campo.getEditText() == null || campo.getEditText().getText() == null
                ? "" : campo.getEditText().getText().toString().trim();
    }

    public static void definir(TextInputLayout campo, String texto) {
        if (campo.getEditText() != null) {
            campo.getEditText().setText(texto == null ? "" : texto);
        }
    }

    public static void erro(TextInputLayout campo, String mensagem) {
        campo.setError(mensagem);
    }

    public static void limpar(TextInputLayout... campos) {
        for (TextInputLayout c : campos) {
            c.setError(null);
        }
    }

    public static String textoOuNulo(TextInputLayout campo) {
        String t = texto(campo);
        return t.isEmpty() ? null : t;
    }

    public static boolean aplicarErros(ErroApi erro, Map<String, TextInputLayout> mapa) {
        boolean algum = false;
        for (Map.Entry<String, String> e : erro.campos.entrySet()) {
            TextInputLayout campo = mapa.get(e.getKey());
            if (campo != null) {
                campo.setError(e.getValue());
                algum = true;
            }
        }
        return algum;
    }
}
