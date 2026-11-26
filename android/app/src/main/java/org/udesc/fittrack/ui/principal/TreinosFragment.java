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
import org.udesc.fittrack.data.remote.ApiModelos.TreinoResumo;
import org.udesc.fittrack.data.remote.Chamada.Retorno;
import org.udesc.fittrack.data.remote.FitTrackApi;
import org.udesc.fittrack.ui.comum.Adaptador;
import org.udesc.fittrack.ui.treino.TreinoDetalheActivity;
import org.udesc.fittrack.ui.treino.TreinoFormActivity;
import org.udesc.fittrack.ui.treino.TreinoLinha;

import java.util.List;

public class TreinosFragment extends FragmentoLista<TreinoResumo> {

    private String status;

    private final Adaptador<TreinoResumo> adaptador = new Adaptador<TreinoResumo>(R.layout.item_treino) {
        @Override
        protected void preencher(View linha, TreinoResumo t) {
            TreinoLinha.preencher(linha, t,
                    v -> abrirTela.launch(TreinoDetalheActivity.intent(requireContext(), t.id)));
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
        adicionarChip(R.string.filtro_todos, true, () -> filtrar(null));
        adicionarChip(R.string.status_realizados, false, () -> filtrar("REALIZADO"));
        adicionarChip(R.string.status_planejados, false, () -> filtrar("PLANEJADO"));

        botaoAdicionar.setVisibility(View.VISIBLE);
        botaoAdicionar.setText(R.string.acao_registrar_treino);
        botaoAdicionar.setOnClickListener(v -> abrirTela.launch(TreinoFormActivity.intent(requireContext(), null)));
        recarregar();
    }

    private void filtrar(String novo) {
        status = novo;
        recarregar();
    }

    @Override
    protected void buscar(Retorno<List<TreinoResumo>> retorno) {
        FitTrackApi.treinos(status, retorno);
    }

    @Override
    protected Adaptador<TreinoResumo> adaptador() { return adaptador; }

    @Override
    protected int textoVazio() { return R.string.treinos_vazio; }
}
