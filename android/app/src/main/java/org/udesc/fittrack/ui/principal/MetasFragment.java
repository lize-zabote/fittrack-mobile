package org.udesc.fittrack.ui.principal;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.MetaResposta;
import org.udesc.fittrack.data.remote.Chamada.Retorno;
import org.udesc.fittrack.data.remote.FitTrackApi;
import org.udesc.fittrack.ui.comum.Adaptador;
import org.udesc.fittrack.ui.meta.MetaDetalheActivity;
import org.udesc.fittrack.ui.meta.MetaFormActivity;
import org.udesc.fittrack.ui.meta.MetaLinha;

import java.util.List;

public class MetasFragment extends FragmentoLista<MetaResposta> {

    private String status = "ATIVA";

    private final Adaptador<MetaResposta> adaptador = new Adaptador<MetaResposta>(R.layout.item_meta) {
        @Override
        protected void preencher(View linha, MetaResposta m) {
            MetaLinha.preencher(linha, m, v -> abrirTela.launch(MetaDetalheActivity.intent(requireContext(), m.id)));
        }
    };

    private final ActivityResultLauncher<Intent> abrirTela = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() == Activity.RESULT_OK) {
                    recarregar();
                }
            });

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adicionarChip(R.string.status_ativas, true, () -> filtrar("ATIVA"));
        adicionarChip(R.string.status_concluidas, false, () -> filtrar("CONCLUIDA"));
        adicionarChip(R.string.status_canceladas, false, () -> filtrar("CANCELADA"));
        adicionarChip(R.string.filtro_todas, false, () -> filtrar(null));

        botaoAdicionar.setVisibility(View.VISIBLE);
        botaoAdicionar.setText(R.string.acao_nova_meta);
        botaoAdicionar.setOnClickListener(v -> abrirTela.launch(MetaFormActivity.intent(requireContext(), null)));
        recarregar();
    }

    private void filtrar(String novo) {
        status = novo;
        recarregar();
    }

    @Override
    protected void buscar(Retorno<List<MetaResposta>> retorno) {
        FitTrackApi.metas(status, retorno);
    }

    @Override
    protected Adaptador<MetaResposta> adaptador() { return adaptador; }

    @Override
    protected int textoVazio() { return R.string.metas_vazio; }
}
