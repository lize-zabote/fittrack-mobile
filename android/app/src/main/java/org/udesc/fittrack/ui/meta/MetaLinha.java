package org.udesc.fittrack.ui.meta;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.MetaResposta;
import org.udesc.fittrack.util.Formatos;

public final class MetaLinha {

    private MetaLinha() { }

    public static void preencher(View linha, MetaResposta m, View.OnClickListener aoTocar) {
        Context c = linha.getContext();
        TextView titulo = linha.findViewById(R.id.titulo);
        TextView percentual = linha.findViewById(R.id.percentual);
        LinearProgressIndicator barra = linha.findViewById(R.id.barra);
        TextView detalhe = linha.findViewById(R.id.detalhe);
        TextView aviso = linha.findViewById(R.id.aviso);

        double pct = m.percentualConcluido == null ? 0 : m.percentualConcluido;
        titulo.setText(m.titulo);
        percentual.setText(Formatos.percentual(pct));
        barra.setProgress((int) Math.round(pct));
        detalhe.setText(c.getString(R.string.fmt_meta_detalhe,
                Formatos.numero(m.valorAtual, 2), Formatos.numero(m.valorAlvo, 2), m.unidade,
                Formatos.data(m.dataLimite)));
        String textoAviso = null;
        if (m.vencida) {
            textoAviso = c.getString(R.string.meta_vencida);
        } else if (!"ATIVA".equals(m.status)) {
            textoAviso = Formatos.statusMeta(c, m.status);
        }
        aviso.setVisibility(textoAviso == null ? View.GONE : View.VISIBLE);
        aviso.setText(textoAviso);
        linha.setContentDescription(c.getString(R.string.desc_meta_linha, m.titulo, Formatos.percentual(pct)));
        linha.setOnClickListener(aoTocar);
    }
}
