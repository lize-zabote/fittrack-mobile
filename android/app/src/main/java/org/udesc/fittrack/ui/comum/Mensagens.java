package org.udesc.fittrack.ui.comum;

import android.view.View;

import com.google.android.material.snackbar.Snackbar;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ErroApi;

public final class Mensagens {

    private Mensagens() { }

    public static void info(View ancora, int texto) {
        Snackbar.make(ancora, texto, Snackbar.LENGTH_SHORT).show();
    }

    public static void info(View ancora, String texto) {
        Snackbar.make(ancora, texto, Snackbar.LENGTH_LONG).show();
    }

    public static void erro(View ancora, ErroApi erro, Runnable tentarDeNovo) {
        Snackbar snack = Snackbar.make(ancora, erro.texto(ancora.getContext()), Snackbar.LENGTH_LONG);
        if (tentarDeNovo != null && (erro.ehRede() || erro.tipo == ErroApi.Tipo.SERVIDOR)) {
            snack.setAction(R.string.acao_tentar_de_novo, v -> tentarDeNovo.run());
            snack.setDuration(Snackbar.LENGTH_INDEFINITE);
        }
        snack.show();
    }
}
