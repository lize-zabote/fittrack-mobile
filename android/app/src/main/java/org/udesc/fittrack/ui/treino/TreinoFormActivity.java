package org.udesc.fittrack.ui.treino;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.*;
import org.udesc.fittrack.data.remote.ErroApi;
import org.udesc.fittrack.data.remote.FitTrackApi;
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

public class TreinoFormActivity extends BaseActivity {

    private static final String EXTRA_TREINO = "treino";

    public static Intent intent(Context c, Integer treinoId) {
        Intent i = new Intent(c, TreinoFormActivity.class);
        if (treinoId != null) {
            i.putExtra(EXTRA_TREINO, treinoId);
        }
        return i;
    }

    private static class Cartao {
        View raiz;
        TextView numero;
        MaterialButton botaoRemover;
        TextInputLayout campoExercicio;
        MaterialAutoCompleteTextView listaExercicio;
        TextInputLayout campoSeries;
        TextInputLayout campoRepeticoes;
        TextInputLayout campoCarga;
        TextInputLayout campoDistancia;
        TextInputLayout campoTempo;
        Opcoes<Integer> exercicios;
        Integer exercicioPendente;
    }

    private MaterialToolbar toolbar;
    private LinearProgressIndicator progresso;
    private TextView erroGeral;
    private TextInputLayout campoTitulo;
    private TextInputLayout campoData;
    private TextInputLayout campoDuracao;
    private TextInputLayout campoModalidade;
    private MaterialAutoCompleteTextView listaModalidade;
    private TextInputLayout campoIntensidade;
    private MaterialAutoCompleteTextView listaIntensidade;
    private TextInputLayout campoObservacoes;
    private LinearLayout containerExercicios;
    private TextView erroExercicios;
    private MaterialButton botaoAdicionarExercicio;
    private MaterialButton botaoSalvar;

    private Integer treinoId;
    private final List<Cartao> cartoes = new ArrayList<>();
    private Opcoes<String> intensidade;
    private Opcoes<Integer> modalidade;
    private Integer modalidadeAtual;
    private List<Exercicio> exerciciosDisponiveis = new ArrayList<>();
    private final Map<Integer, List<Exercicio>> exerciciosPorModalidade = new HashMap<>();
    private TreinoResposta paraPreencher;
    private boolean preenchido;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_treino_form);
        toolbar = findViewById(R.id.toolbar);
        progresso = findViewById(R.id.progresso);
        erroGeral = findViewById(R.id.erroGeral);
        campoTitulo = findViewById(R.id.campoTitulo);
        campoData = findViewById(R.id.campoData);
        campoDuracao = findViewById(R.id.campoDuracao);
        campoModalidade = findViewById(R.id.campoModalidade);
        listaModalidade = findViewById(R.id.listaModalidade);
        campoIntensidade = findViewById(R.id.campoIntensidade);
        listaIntensidade = findViewById(R.id.listaIntensidade);
        campoObservacoes = findViewById(R.id.campoObservacoes);
        containerExercicios = findViewById(R.id.containerExercicios);
        erroExercicios = findViewById(R.id.erroExercicios);
        botaoAdicionarExercicio = findViewById(R.id.botaoAdicionarExercicio);
        botaoSalvar = findViewById(R.id.botaoSalvar);
        configurarToolbar(toolbar, true);

        treinoId = getIntent().hasExtra(EXTRA_TREINO) ? getIntent().getIntExtra(EXTRA_TREINO, -1) : null;
        toolbar.setTitle(treinoId != null ? R.string.treino_editar : R.string.acao_registrar_treino);

        intensidade = new Opcoes<>(this, listaIntensidade, Arrays.asList("LEVE", "MODERADA", "VIGOROSA"),
                Arrays.asList(getString(R.string.intensidade_leve), getString(R.string.intensidade_moderada),
                        getString(R.string.intensidade_vigorosa)));
        SeletorData.ligar(campoData, getSupportFragmentManager());

        if (treinoId == null) {
            preenchido = true;
            Campos.definir(campoData, Formatos.data(LocalDate.now()));
            adicionarCartao(null);
        }

        botaoAdicionarExercicio.setOnClickListener(v -> adicionarCartao(null));
        botaoSalvar.setOnClickListener(v -> salvar());

        carregarModalidades();
        if (treinoId != null) {
            carregarTreino();
        }
    }

    private void carregarModalidades() {
        FitTrackApi.modalidades(resultado -> {
            if (!resultado.ok()) {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, this::carregarModalidades);
                return;
            }
            List<Integer> ids = new ArrayList<>();
            List<String> nomes = new ArrayList<>();
            for (Modalidade m : resultado.dados) {
                ids.add(m.id);
                nomes.add(m.nome);
            }
            modalidade = new Opcoes<>(this, listaModalidade, ids, nomes);
            listaModalidade.setOnItemClickListener((pai, v, pos, id) -> {
                modalidadeAtual = modalidade.selecionado();
                if (modalidadeAtual != null) {
                    carregarExercicios(modalidadeAtual);
                }
            });
            if (modalidadeAtual != null) {
                modalidade.selecionar(modalidadeAtual);
                carregarExercicios(modalidadeAtual);
            }
            tentarPreencher();
        });
    }

    private void carregarTreino() {
        FitTrackApi.treino(treinoId, resultado -> {
            if (!resultado.ok()) {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, this::carregarTreino);
            } else if (!preenchido) {
                paraPreencher = resultado.dados;
                tentarPreencher();
            }
        });
    }

    private void carregarExercicios(int idModalidade) {
        List<Exercicio> guardados = exerciciosPorModalidade.get(idModalidade);
        if (guardados != null) {
            mostrarExercicios(guardados);
            return;
        }
        FitTrackApi.exercicios(idModalidade, resultado -> {
            if (resultado.ok()) {
                exerciciosPorModalidade.put(idModalidade, resultado.dados);
                mostrarExercicios(resultado.dados);
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro,
                        () -> carregarExercicios(idModalidade));
            }
        });
    }

    private void mostrarExercicios(List<Exercicio> lista) {
        exerciciosDisponiveis = lista;
        for (Cartao c : cartoes) {
            aplicarExercicios(c);
        }
    }

    private void tentarPreencher() {
        if (preenchido || paraPreencher == null || modalidade == null) {
            return;
        }
        preenchido = true;
        TreinoResposta t = paraPreencher;
        Campos.definir(campoTitulo, t.titulo);
        Campos.definir(campoData, Formatos.data(t.data));
        Campos.definir(campoDuracao, String.valueOf(t.duracaoMin));
        Campos.definir(campoObservacoes, t.observacoes);
        intensidade.selecionar(t.intensidade);
        modalidadeAtual = t.modalidade.id;
        modalidade.selecionar(modalidadeAtual);
        for (ItemResposta item : t.exercicios) {
            ItemRequest r = new ItemRequest();
            r.exercicioId = item.exercicio.id;
            r.series = item.series;
            r.repeticoes = item.repeticoes;
            r.cargaKg = item.cargaKg;
            r.distanciaKm = item.distanciaKm;
            r.tempoSeg = item.tempoSeg;
            adicionarCartao(r);
        }
        carregarExercicios(modalidadeAtual);
    }

    private void adicionarCartao(@Nullable ItemRequest inicial) {
        Cartao cartao = new Cartao();
        cartao.raiz = getLayoutInflater().inflate(R.layout.item_exercicio_form, containerExercicios, false);
        cartao.numero = cartao.raiz.findViewById(R.id.numero);
        cartao.botaoRemover = cartao.raiz.findViewById(R.id.botaoRemover);
        cartao.campoExercicio = cartao.raiz.findViewById(R.id.campoExercicio);
        cartao.listaExercicio = cartao.raiz.findViewById(R.id.listaExercicio);
        cartao.campoSeries = cartao.raiz.findViewById(R.id.campoSeries);
        cartao.campoRepeticoes = cartao.raiz.findViewById(R.id.campoRepeticoes);
        cartao.campoCarga = cartao.raiz.findViewById(R.id.campoCarga);
        cartao.campoDistancia = cartao.raiz.findViewById(R.id.campoDistancia);
        cartao.campoTempo = cartao.raiz.findViewById(R.id.campoTempo);
        cartoes.add(cartao);
        containerExercicios.addView(cartao.raiz);

        cartao.botaoRemover.setOnClickListener(v -> {
            cartoes.remove(cartao);
            containerExercicios.removeView(cartao.raiz);
            renumerar();
        });
        if (inicial != null) {
            cartao.exercicioPendente = inicial.exercicioId;
            Campos.definir(cartao.campoSeries, inicial.series == null ? "" : String.valueOf(inicial.series));
            Campos.definir(cartao.campoRepeticoes, inicial.repeticoes == null ? "" : String.valueOf(inicial.repeticoes));
            Campos.definir(cartao.campoCarga, inicial.cargaKg == null ? "" : Formatos.numero(inicial.cargaKg, 2));
            Campos.definir(cartao.campoDistancia, inicial.distanciaKm == null ? "" : Formatos.numero(inicial.distanciaKm, 2));
            Campos.definir(cartao.campoTempo, inicial.tempoSeg == null ? "" : Formatos.numero(inicial.tempoSeg / 60.0, 1));
        }
        renumerar();
        aplicarExercicios(cartao);
    }

    private void renumerar() {
        for (int i = 0; i < cartoes.size(); i++) {
            cartoes.get(i).numero.setText(getString(R.string.exercicio_numero, i + 1));
        }
    }

    private void aplicarExercicios(Cartao c) {
        if (exerciciosDisponiveis.isEmpty()) {
            return;
        }
        Integer atual = c.exercicios != null ? c.exercicios.selecionado() : null;
        List<Integer> ids = new ArrayList<>();
        List<String> nomes = new ArrayList<>();
        for (Exercicio e : exerciciosDisponiveis) {
            ids.add(e.id);
            nomes.add(e.nome);
        }
        c.exercicios = new Opcoes<>(this, c.listaExercicio, ids, nomes);
        Integer escolhido = c.exercicioPendente != null ? c.exercicioPendente : atual;
        c.exercicioPendente = null;
        if (escolhido != null && ids.contains(escolhido)) {
            c.exercicios.selecionar(escolhido);
        } else {
            c.listaExercicio.setText("", false);
        }
    }

    private List<ItemRequest> lerCartoes() {
        List<ItemRequest> itens = new ArrayList<>();
        for (int i = 0; i < cartoes.size(); i++) {
            Cartao c = cartoes.get(i);
            ItemRequest r = new ItemRequest();
            r.exercicioId = c.exercicios != null ? c.exercicios.selecionado() : c.exercicioPendente;
            r.ordem = i + 1;
            r.series = Formatos.lerInteiro(Campos.texto(c.campoSeries));
            r.repeticoes = Formatos.lerInteiro(Campos.texto(c.campoRepeticoes));
            r.cargaKg = Formatos.lerNumero(Campos.texto(c.campoCarga));
            r.distanciaKm = Formatos.lerNumero(Campos.texto(c.campoDistancia));
            Double min = Formatos.lerNumero(Campos.texto(c.campoTempo));
            r.tempoSeg = min == null ? null : (int) Math.round(min * 60);
            itens.add(r);
        }
        return itens;
    }

    private void salvar() {
        limparErros();
        boolean valido = true;
        String titulo = Campos.texto(campoTitulo);
        LocalDate data = Formatos.lerData(Campos.texto(campoData));
        Integer duracao = Formatos.lerInteiro(Campos.texto(campoDuracao));
        Integer modalidadeId = modalidade == null ? null : modalidade.selecionado();
        String intens = intensidade.selecionado();
        if (titulo.isEmpty()) { Campos.erro(campoTitulo, getString(R.string.erro_informe_titulo)); valido = false; }
        if (data == null) { Campos.erro(campoData, getString(R.string.erro_informe_data)); valido = false; }
        if (duracao == null || duracao <= 0) { Campos.erro(campoDuracao, getString(R.string.erro_duracao)); valido = false; }
        if (modalidadeId == null) { Campos.erro(campoModalidade, getString(R.string.erro_escolha_modalidade)); valido = false; }
        if (intens == null) { Campos.erro(campoIntensidade, getString(R.string.erro_escolha_intensidade)); valido = false; }
        List<ItemRequest> itens = lerCartoes();
        if (itens.isEmpty()) {
            erroExercicios.setText(R.string.erro_inclua_exercicio);
            erroExercicios.setVisibility(View.VISIBLE);
            valido = false;
        }
        for (int i = 0; i < itens.size(); i++) {
            ItemRequest r = itens.get(i);
            if (r.exercicioId == null) {
                Campos.erro(cartoes.get(i).campoExercicio, getString(R.string.erro_escolha_exercicio));
                valido = false;
            }
            boolean forca = r.series != null && r.repeticoes != null;
            boolean aerobico = r.distanciaKm != null || r.tempoSeg != null;
            if (!forca && !aerobico) {
                if (r.exercicioId != null) {
                    Campos.erro(cartoes.get(i).campoExercicio, getString(R.string.erro_series_ou_distancia));
                }
                valido = false;
            }
        }
        if (!valido) {
            return;
        }
        TreinoRequest corpo = new TreinoRequest();
        corpo.titulo = titulo;
        corpo.data = data;
        corpo.modalidadeId = modalidadeId;
        corpo.duracaoMin = duracao;
        corpo.intensidade = intens;
        corpo.observacoes = Campos.textoOuNulo(campoObservacoes);
        corpo.exercicios = itens;

        progresso.setVisibility(View.VISIBLE);
        botaoSalvar.setEnabled(false);
        FitTrackApi.salvarTreino(treinoId, corpo, resultado -> {
            progresso.setVisibility(View.INVISIBLE);
            botaoSalvar.setEnabled(true);
            if (resultado.ok()) {
                Toast.makeText(this, R.string.treino_salvo, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                mostrarErros(resultado.erro);
            }
        });
    }

    private void limparErros() {
        Campos.limpar(campoTitulo, campoData, campoDuracao, campoModalidade, campoIntensidade, campoObservacoes);
        erroGeral.setVisibility(View.GONE);
        erroExercicios.setVisibility(View.GONE);
        for (Cartao c : cartoes) {
            Campos.limpar(c.campoExercicio, c.campoSeries, c.campoRepeticoes, c.campoCarga,
                    c.campoDistancia, c.campoTempo);
        }
    }

    private void mostrarErros(ErroApi erro) {
        Map<String, TextInputLayout> campos = new HashMap<>();
        campos.put("titulo", campoTitulo);
        campos.put("data", campoData);
        campos.put("duracaoMin", campoDuracao);
        campos.put("modalidadeId", campoModalidade);
        campos.put("intensidade", campoIntensidade);
        campos.put("observacoes", campoObservacoes);
        if (!Campos.aplicarErros(erro, campos)) {
            erroGeral.setText(erro.texto(this));
            erroGeral.setVisibility(View.VISIBLE);
        }
    }
}
