package org.udesc.fittrack.ui.meta;

import org.udesc.fittrack.data.remote.FitTrackApi;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.MetaResposta;
import org.udesc.fittrack.data.remote.ApiModelos.ProgressoItem;
import org.udesc.fittrack.data.remote.ApiModelos.ProgressoRequest;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.comum.DialogoConfirmacao;
import org.udesc.fittrack.ui.comum.Mensagens;
import org.udesc.fittrack.util.Campos;
import org.udesc.fittrack.util.Formatos;
import org.udesc.fittrack.util.SeletorData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MetaDetalheActivity extends BaseActivity {

    private LinearProgressIndicator barra;
    private MaterialButton botaoProgresso;
    private LinearLayout listaHistorico;
    private TextView percentual;
    private LinearProgressIndicator progresso;
    private TextView situacao;
    private TextView titulo;
    private MaterialToolbar toolbar;
    private TextView valores;
    private TextView vazioHistorico;

    private static final String EXTRA_META = "meta";

    public static Intent intent(Context c, int metaId) {
        Intent i = new Intent(c, MetaDetalheActivity.class);
        i.putExtra(EXTRA_META, metaId);
        return i;
    }

    private int metaId;
    private MetaResposta atual;
    private AlertDialog dialogoProgresso;
    private TextInputLayout campoData;
    private TextInputLayout campoValor;
    private TextInputLayout campoObservacao;

    private final ActivityResultLauncher<Intent> abrirFormulario = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                    carregar();
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meta_detalhe);
        barra = findViewById(R.id.barra);
        botaoProgresso = findViewById(R.id.botaoProgresso);
        listaHistorico = findViewById(R.id.listaHistorico);
        percentual = findViewById(R.id.percentual);
        progresso = findViewById(R.id.progresso);
        situacao = findViewById(R.id.situacao);
        titulo = findViewById(R.id.titulo);
        toolbar = findViewById(R.id.toolbar);
        valores = findViewById(R.id.valores);
        vazioHistorico = findViewById(R.id.vazioHistorico);
        configurarToolbar(toolbar, true);

        metaId = getIntent().getIntExtra(EXTRA_META, -1);

        toolbar.inflateMenu(R.menu.menu_meta_detalhe);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.acao_editar) {
                abrirFormulario.launch(MetaFormActivity.intent(this, metaId));
            } else if (id == R.id.acao_cancelar_meta) {
                DialogoConfirmacao.mostrar(this, R.string.cancelar_meta_titulo, R.string.cancelar_meta_mensagem,
                        R.string.acao_cancelar_meta, this::cancelar);
            } else if (id == R.id.acao_excluir) {
                DialogoConfirmacao.mostrar(this, R.string.excluir_meta_titulo, R.string.excluir_meta_mensagem,
                        R.string.acao_excluir, this::excluir);
            }
            return true;
        });
        atualizarMenu();
        botaoProgresso.setOnClickListener(v -> abrirDialogoProgresso());

        carregar();
    }

    private void atualizarMenu() {
        Menu menu = toolbar.getMenu();
        boolean pode = atual != null;
        menu.findItem(R.id.acao_editar).setVisible(pode);
        menu.findItem(R.id.acao_excluir).setVisible(pode);
        menu.findItem(R.id.acao_cancelar_meta).setVisible(pode && "ATIVA".equals(atual.status));
    }

    private void mostrar(MetaResposta m) {
        atual = m;
        atualizarMenu();
        double pct = m.percentualConcluido == null ? 0 : m.percentualConcluido;
        titulo.setText(m.titulo);
        situacao.setText(m.vencida ? getString(R.string.meta_vencida) : Formatos.statusMeta(this, m.status));
        percentual.setText(Formatos.percentual(pct));
        barra.setProgress((int) Math.round(pct));
        valores.setText(getString(R.string.fmt_meta_valores,
                Formatos.numero(m.valorAtual, 2), m.unidade, Formatos.numero(m.valorAlvo, 2),
                Formatos.numero(m.valorInicial, 2), Formatos.tipoMeta(this, m.tipo), Formatos.data(m.dataLimite)));
        // só dá para registrar progresso em meta ativa
        botaoProgresso.setVisibility("ATIVA".equals(m.status) ? View.VISIBLE : View.GONE);
    }

    private void mostrarHistorico(List<ProgressoItem> itens) {
        listaHistorico.removeAllViews();
        vazioHistorico.setVisibility(itens.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = itens.size() - 1; i >= 0; i--) {
            ProgressoItem p = itens.get(i);
            View linha = getLayoutInflater().inflate(R.layout.item_progresso, listaHistorico, false);
            TextView textoValor = linha.findViewById(R.id.valor);
            TextView textoObservacao = linha.findViewById(R.id.observacao);
            String unidade = atual == null ? "" : " " + atual.unidade;
            textoValor.setText(getString(R.string.fmt_progresso_linha, Formatos.data(p.data),
                    Formatos.numero(p.valor, 2) + unidade));
            if (p.observacao != null && !p.observacao.isEmpty()) {
                textoObservacao.setText(p.observacao);
                textoObservacao.setVisibility(View.VISIBLE);
            }
            listaHistorico.addView(linha);
        }
    }

    private void abrirDialogoProgresso() {
        View dialogo = getLayoutInflater().inflate(R.layout.dialog_progresso, null);
        campoData = dialogo.findViewById(R.id.campoData);
        campoValor = dialogo.findViewById(R.id.campoValor);
        campoObservacao = dialogo.findViewById(R.id.campoObservacao);
        SeletorData.ligar(campoData, getSupportFragmentManager());
        Campos.definir(campoData, Formatos.data(LocalDate.now()));
        dialogoProgresso = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.acao_registrar_progresso)
                .setView(dialogo)
                .setNegativeButton(R.string.acao_cancelar, null)
                .setPositiveButton(R.string.acao_salvar, null)
                .create();
        dialogoProgresso.setOnShowListener(d -> dialogoProgresso
                .getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> enviarProgresso()));
        dialogoProgresso.show();
    }

    private void enviarProgresso() {
        Campos.limpar(campoData, campoValor, campoObservacao);
        LocalDate data = Formatos.lerData(Campos.texto(campoData));
        Double valor = Formatos.lerNumero(Campos.texto(campoValor));
        boolean valido = true;
        if (data == null) { Campos.erro(campoData, getString(R.string.erro_informe_data)); valido = false; }
        if (valor == null) { Campos.erro(campoValor, getString(R.string.erro_informe_valor)); valido = false; }
        if (!valido) {
            return;
        }
        ProgressoRequest corpo = new ProgressoRequest();
        corpo.data = data;
        corpo.valor = valor;
        corpo.observacao = Campos.textoOuNulo(campoObservacao);
        FitTrackApi.registrarProgresso(metaId, corpo, resultado -> {
            if (resultado.ok()) {
                if (dialogoProgresso != null) {
                    dialogoProgresso.dismiss();
                }
                setResult(RESULT_OK);
                carregar();
                if ("CONCLUIDA".equals(resultado.dados.meta.status)) {
                    new MaterialAlertDialogBuilder(this)
                            .setTitle(R.string.meta_parabens_titulo)
                            .setMessage(R.string.meta_parabens_mensagem)
                            .setPositiveButton(R.string.acao_ok, null)
                            .show();
                }
            } else {
                Map<String, TextInputLayout> mapa = new HashMap<>();
                mapa.put("data", campoData);
                mapa.put("valor", campoValor);
                mapa.put("observacao", campoObservacao);
                if (!Campos.aplicarErros(resultado.erro, mapa)) {
                    Mensagens.erro(findViewById(android.R.id.content), resultado.erro, null);
                }
            }

        });
    }

    private void carregar() {
        progresso.setVisibility(View.VISIBLE);
        FitTrackApi.meta(metaId, resultado -> {
            progresso.setVisibility(View.INVISIBLE);
            if (resultado.ok()) {
                mostrar(resultado.dados);
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, this::carregar);
            }
        });
        FitTrackApi.progressos(metaId, resultado -> {
            if (resultado.ok()) {
                mostrarHistorico(resultado.dados);
            }
        });
    }

    private void cancelar() {
        FitTrackApi.cancelarMeta(metaId, resultado -> {
            if (resultado.ok()) {
                setResult(RESULT_OK);
                mostrar(resultado.dados);
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, null);
            }
        });
    }

    private void excluir() {
        FitTrackApi.excluirMeta(metaId, resultado -> {
            if (resultado.ok()) {
                setResult(RESULT_OK);
                finish();
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, null);
            }
        });
    }
}
