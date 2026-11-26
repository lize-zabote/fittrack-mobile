package org.udesc.fittrack.regra;

import java.util.regex.Pattern;

public final class SenhaPolicy {

    public static final String REGEX = "^(?=.*\\p{L})(?=.*\\d).{8,}$";
    public static final String MENSAGEM = "A senha deve ter ao menos 8 caracteres, com letra e número.";
    private static final Pattern PADRAO = Pattern.compile(REGEX);

    private SenhaPolicy() { }

    public static boolean valida(String senha) {
        return senha != null && PADRAO.matcher(senha).matches();
    }
}
