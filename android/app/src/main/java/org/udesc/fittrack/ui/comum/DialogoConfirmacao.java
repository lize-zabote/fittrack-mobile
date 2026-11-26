package org.udesc.fittrack.ui.comum;

import android.content.Context;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.udesc.fittrack.R;

public final class DialogoConfirmacao {

    private DialogoConfirmacao() { }

    public static void mostrar(Context contexto, int titulo, int mensagem, int rotuloConfirmar, Runnable aoConfirmar) {
        new MaterialAlertDialogBuilder(contexto)
                .setTitle(titulo)
                .setMessage(mensagem)
                .setNegativeButton(R.string.acao_cancelar, null)
                .setPositiveButton(rotuloConfirmar, (d, i) -> aoConfirmar.run())
                .show();
    }
}
