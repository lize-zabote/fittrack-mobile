package org.udesc.fittrack.ui.comum;

import android.content.Context;
import android.content.Intent;

import org.udesc.fittrack.ui.principal.MainActivity;

public final class Navegacao {

    private Navegacao() { }

    public static void abrirInicial(Context contexto) {
        Intent intent = new Intent(contexto, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        contexto.startActivity(intent);
    }
}
