package org.udesc.fittrack.ui.meta;

import org.udesc.fittrack.data.remote.FitTrackApi;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputLayout;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.MetaRequest;
import org.udesc.fittrack.data.remote.ApiModelos.MetaResposta;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.comum.Mensagens;
import org.udesc.fittrack.util.Campos;
import org.udesc.fittrack.util.Formatos;
import org.udesc.fittrack.util.Opcoes;
import org.udesc.fittrack.util.SeletorData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MetaFormActivity extends BaseActivity {

    private MaterialButton botaoSalvar;
    private TextInputLayout campoAlvo;
    private TextInputLayout campoInicial;
    private TextInputLayout campoPrazo;
    private TextInputLayout campoTipo;
    private TextInputLayout campoTitulo;
    private TextInputLayout campoUnidade;
    private TextView erroGeral;
    private MaterialAutoCompleteTextView listaTipo;
    private LinearProgressIndicator progresso;
    private MaterialToolbar toolbar;

    private static final String EXTRA_META = "meta";
    private static final List<String> TIPOS = Arrays.asList(
            "PESO", "FREQUENCIA", "DISTANCIA", "CARGA", "TEMPO", "PERSONALIZADA");
    private static final List<String> UNIDADES = Arrays.asList("kg", "treinos", "km", "kg", "min", "");

    public static Intent intent(Context c, Integer metaId) {
        Intent i = new Intent(c, MetaFormActivity.class);
        if (metaId != null) {
            i.putExtra(EXTRA_META, metaId);
        }
        return i;
    }

    private Integer metaId;
    private Opcoes<String> tipo;
    private boolean preenchido;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meta_form);
        botaoSalvar = findViewById(R.id.botaoSalvar);
        campoAlvo = findViewById(R.id.campoAlvo);
        campoInicial = findViewById(R.id.campoInicial);
        campoPrazo = findViewById(R.id.campoPrazo);
        campoTipo = findViewById(R.id.campoTipo);
        campoTitulo = findViewById(R.id.campoTitulo);
        campoUnidade = findViewById(R.id.campoUnidade);
        erroGeral = findViewById(R.id.erroGeral);
        listaTipo = findViewById(R.id.listaTipo);
        progresso = findViewById(R.id.progresso);
        toolbar = findViewById(R.id.toolbar);
        configurarToolbar(toolbar, true);

        metaId = getIntent().hasExtra(EXTRA_META) ? getIntent().getIntExtra(EXTRA_META, -1) : null;
        toolbar.setTitle(metaId != null ? R.string.meta_editar : R.string.acao_nova_meta);

        List<String> rotulos = new ArrayList<>();
        for (String t : TIPOS) {
            rotulos.add(Formatos.tipoMeta(this, t));
        }
        tipo = new Opcoes<>(this, listaTipo, TIPOS, rotulos);
        // sugere a unidade pelo tipo
        listaTipo.setOnItemClickListener((pai, v, pos, id) -> {
            if (Campos.texto(campoUnidade).isEmpty()) {
                Campos.definir(campoUnidade, UNIDADES.get(pos));
            }
        });
        SeletorData.ligar(campoPrazo, getSupportFragmentManager());
        preenchido = savedInstanceState != null;

        botaoSalvar.setOnClickListener(v -> salvar());

        if (metaId != null && savedInstanceState == null) {
            carregar();
        }
    }

    private void preencher(MetaResposta m) {
        Campos.definir(campoTitulo, m.titulo);
        tipo.selecionar(m.tipo);
        Campos.definir(campoInicial, Formatos.numero(m.valorInicial, 2));
        Campos.definir(campoAlvo, Formatos.numero(m.valorAlvo, 2));
        Campos.definir(campoUnidade, m.unidade);
        Campos.definir(campoPrazo, Formatos.data(m.dataLimite));
    }

    private void salvar() {
        Campos.limpar(campoTitulo, campoTipo, campoInicial, campoAlvo, campoUnidade, campoPrazo);
        erroGeral.setVisibility(View.GONE);
        String titulo = Campos.texto(campoTitulo);
        String tipoEscolhido = tipo.selecionado();
        Double inicial = Formatos.lerNumero(Campos.texto(campoInicial));
        Double alvo = Formatos.lerNumero(Campos.texto(campoAlvo));
        String unidade = Campos.texto(campoUnidade);
        LocalDate prazo = Formatos.lerData(Campos.texto(campoPrazo));

        boolean valido = true;
        if (titulo.isEmpty()) { Campos.erro(campoTitulo, getString(R.string.erro_informe_titulo)); valido = false; }
        if (tipoEscolhido == null) { Campos.erro(campoTipo, getString(R.string.erro_escolha_tipo)); valido = false; }
        if (inicial == null) { Campos.erro(campoInicial, getString(R.string.erro_informe_valor)); valido = false; }
        if (alvo == null) { Campos.erro(campoAlvo, getString(R.string.erro_informe_valor)); valido = false; }
        if (inicial != null && alvo != null && inicial.equals(alvo)) {
            Campos.erro(campoAlvo, getString(R.string.erro_alvo_igual_inicial));
            valido = false;
        }
        if (unidade.isEmpty()) { Campos.erro(campoUnidade, getString(R.string.erro_informe_unidade)); valido = false; }
        if (prazo == null) { Campos.erro(campoPrazo, getString(R.string.erro_informe_prazo)); valido = false; }
        if (!valido) {
            return;
        }
        MetaRequest corpo = new MetaRequest();
        corpo.titulo = titulo;
        corpo.tipo = tipoEscolhido;
        corpo.valorInicial = inicial;
        corpo.valorAlvo = alvo;
        corpo.unidade = unidade;
        corpo.dataLimite = prazo;
        progresso.setVisibility(View.VISIBLE);
        botaoSalvar.setEnabled(false);
        FitTrackApi.salvarMeta(metaId, corpo, resultado -> {
            progresso.setVisibility(View.INVISIBLE);
            botaoSalvar.setEnabled(true);
            if (resultado.ok()) {
                Toast.makeText(this, R.string.meta_salva, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Map<String, TextInputLayout> campos = new HashMap<>();
                campos.put("titulo", campoTitulo);
                campos.put("tipo", campoTipo);
                campos.put("valorInicial", campoInicial);
                campos.put("valorAlvo", campoAlvo);
                campos.put("unidade", campoUnidade);
                campos.put("dataLimite", campoPrazo);
                if (!Campos.aplicarErros(resultado.erro, campos)) {
                    erroGeral.setText(resultado.erro.texto(this));
                    erroGeral.setVisibility(View.VISIBLE);
                }
            }

        });
    }

    private void carregar() {
        FitTrackApi.meta(metaId, resultado -> {
            if (!resultado.ok()) {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, this::carregar);
            } else if (!preenchido) {
                preenchido = true;
                preencher(resultado.dados);
            }
        });
    }
}
