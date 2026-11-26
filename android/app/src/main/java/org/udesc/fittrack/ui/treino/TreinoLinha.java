package org.udesc.fittrack.ui.treino;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.TreinoResumo;
import org.udesc.fittrack.util.Formatos;

public final class TreinoLinha {

    private TreinoLinha() { }

    public static void preencher(View linha, TreinoResumo t, View.OnClickListener aoTocar) {
        Context c = linha.getContext();
        TextView titulo = linha.findViewById(R.id.titulo);
        TextView situacao = linha.findViewById(R.id.situacao);
        TextView detalhe = linha.findViewById(R.id.detalhe);

        titulo.setText(t.titulo);
        situacao.setText(Formatos.statusTreino(c, t.status));
        detalhe.setText(Formatos.data(t.data) + " · " + t.modalidade.nome + " · " + Formatos.minutos(c, t.duracaoMin));
        linha.setOnClickListener(aoTocar);
    }
}
