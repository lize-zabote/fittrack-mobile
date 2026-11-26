package org.udesc.fittrack.ui.principal;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.data.remote.ApiModelos.MetaResposta;
import org.udesc.fittrack.data.remote.ApiModelos.PainelResposta;
import org.udesc.fittrack.data.remote.ApiModelos.TreinoResumo;
import org.udesc.fittrack.data.remote.FitTrackApi;
import org.udesc.fittrack.ui.comum.Mensagens;
import org.udesc.fittrack.ui.meta.MetaDetalheActivity;
import org.udesc.fittrack.ui.meta.MetaLinha;
import org.udesc.fittrack.ui.treino.TreinoDetalheActivity;
import org.udesc.fittrack.ui.treino.TreinoFormActivity;
import org.udesc.fittrack.ui.treino.TreinoLinha;

import java.util.List;

public class PainelFragment extends Fragment {

    private View raiz;
    private SwipeRefreshLayout atualizar;
    private TextView saudacao;
    private GridLayout indicadores;
    private TextView omsTexto;
    private LinearProgressIndicator omsBarra;
    private LinearLayout listaMetas;
    private TextView vazioMetas;
    private LinearLayout listaProximos;
    private TextView vazioProximos;
    private LinearLayout listaUltimos;
    private TextView vazioUltimos;
    private ExtendedFloatingActionButton botaoRegistrar;
    private TextView indTreinos;
    private TextView indMinutos;

    private final ActivityResultLauncher<Intent> abrirTela = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() == Activity.RESULT_OK) {
                    carregar();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        raiz = inflater.inflate(R.layout.fragment_painel, container, false);
        atualizar = raiz.findViewById(R.id.atualizar);
        saudacao = raiz.findViewById(R.id.saudacao);
        indicadores = raiz.findViewById(R.id.indicadores);
        omsTexto = raiz.findViewById(R.id.omsTexto);
        omsBarra = raiz.findViewById(R.id.omsBarra);
        listaMetas = raiz.findViewById(R.id.listaMetas);
        vazioMetas = raiz.findViewById(R.id.vazioMetas);
        listaProximos = raiz.findViewById(R.id.listaProximos);
        vazioProximos = raiz.findViewById(R.id.vazioProximos);
        listaUltimos = raiz.findViewById(R.id.listaUltimos);
        vazioUltimos = raiz.findViewById(R.id.vazioUltimos);
        botaoRegistrar = raiz.findViewById(R.id.botaoRegistrar);
        return raiz;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        indTreinos = indicador(getString(R.string.ind_treinos));
        indMinutos = indicador(getString(R.string.ind_minutos));

        if (Sessao.usuario() != null) {
            String primeiroNome = Sessao.usuario().nome.split(" ")[0];
            saudacao.setText(getString(R.string.painel_ola, primeiroNome));
        }
        botaoRegistrar.setOnClickListener(v -> abrirTela.launch(TreinoFormActivity.intent(requireContext(), null)));
        atualizar.setOnRefreshListener(this::carregar);
        carregar();
    }

    private void carregar() {
        atualizar.setRefreshing(true);
        FitTrackApi.painel(resultado -> {
            if (!isAdded() || raiz == null) {
                return; // a tela já foi fechada
            }
            atualizar.setRefreshing(false);
            if (resultado.ok()) {
                mostrar(resultado.dados);
            } else {
                Mensagens.erro(raiz, resultado.erro, this::carregar);
            }
        });
    }

    private TextView indicador(String rotulo) {
        View item = getLayoutInflater().inflate(R.layout.item_indicador, indicadores, false);
        TextView textoRotulo = item.findViewById(R.id.rotulo);
        textoRotulo.setText(rotulo);
        indicadores.addView(item);
        return item.findViewById(R.id.valor);
    }

    private void mostrar(PainelResposta p) {
        indTreinos.setText(String.valueOf(p.treinosNaSemana));
        indMinutos.setText(getString(R.string.fmt_minutos, p.minutosAtivos));

        // minutos da semana x 150 min da OMS
        int pct = Math.min(100, p.minutosAtivos * 100 / p.metaOmsMinutos);
        omsTexto.setText(getString(R.string.painel_oms, p.minutosAtivos, p.metaOmsMinutos, pct));
        omsBarra.setProgress(pct);

        mostrarMetas(p.metas);
        mostrarTreinos(listaProximos, vazioProximos, p.proximosTreinos);
        mostrarTreinos(listaUltimos, vazioUltimos, p.ultimosTreinos);
    }

    private void mostrarMetas(List<MetaResposta> metas) {
        listaMetas.removeAllViews();
        vazioMetas.setVisibility(metas.isEmpty() ? View.VISIBLE : View.GONE);
        for (MetaResposta m : metas) {
            View item = getLayoutInflater().inflate(R.layout.item_meta, listaMetas, false);
            MetaLinha.preencher(item, m, v -> abrirTela.launch(MetaDetalheActivity.intent(requireContext(), m.id)));
            listaMetas.addView(item);
        }
    }

    private void mostrarTreinos(LinearLayout lista, TextView vazio, List<TreinoResumo> treinos) {
        lista.removeAllViews();
        vazio.setVisibility(treinos.isEmpty() ? View.VISIBLE : View.GONE);
        for (TreinoResumo t : treinos) {
            View item = getLayoutInflater().inflate(R.layout.item_treino, lista, false);
            TreinoLinha.preencher(item, t, v -> abrirTela.launch(TreinoDetalheActivity.intent(requireContext(), t.id)));
            lista.addView(item);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        raiz = null;
    }
}
