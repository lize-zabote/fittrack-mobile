package org.udesc.fittrack.ui.treino;

import android.Manifest;
import android.content.pm.PackageManager;
import android.net.Uri;
import androidx.core.content.ContextCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import org.udesc.fittrack.data.local.LeitorContatos;
import java.util.List;
import org.udesc.fittrack.data.remote.FitTrackApi;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.view.Menu;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.ItemResposta;
import org.udesc.fittrack.data.remote.ApiModelos.TreinoResposta;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.comum.DialogoConfirmacao;
import org.udesc.fittrack.ui.comum.Mensagens;
import org.udesc.fittrack.util.Formatos;

import java.time.LocalDate;
import java.time.ZoneOffset;

public class TreinoDetalheActivity extends BaseActivity {

    private LinearLayout listaExercicios;
    private TextView observacoes;
    private LinearProgressIndicator progresso;
    private TextView textoResumo;
    private TextView situacao;
    private TextView titulo;
    private TextView tituloObservacoes;
    private MaterialToolbar toolbar;

    private static final String EXTRA_TREINO = "treino";

    public static Intent intent(Context c, int treinoId) {
        Intent i = new Intent(c, TreinoDetalheActivity.class);
        i.putExtra(EXTRA_TREINO, treinoId);
        return i;
    }

    private int treinoId;
    private TreinoResposta atual;
    private LeitorContatos leitorContatos;

    private final ActivityResultLauncher<String> pedirPermissaoContatos = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) {
                    carregarContatos();
                } else {
                    Mensagens.info(findViewById(android.R.id.content), R.string.contatos_permissao_negada);
                }
            });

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
        setContentView(R.layout.activity_treino_detalhe);
        listaExercicios = findViewById(R.id.listaExercicios);
        observacoes = findViewById(R.id.observacoes);
        progresso = findViewById(R.id.progresso);
        textoResumo = findViewById(R.id.resumo);
        situacao = findViewById(R.id.situacao);
        titulo = findViewById(R.id.titulo);
        tituloObservacoes = findViewById(R.id.tituloObservacoes);
        toolbar = findViewById(R.id.toolbar);
        configurarToolbar(toolbar, true);

        treinoId = getIntent().getIntExtra(EXTRA_TREINO, -1);
        leitorContatos = new LeitorContatos(getContentResolver());

        toolbar.inflateMenu(R.menu.menu_treino_detalhe);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.acao_editar) {
                abrirFormulario.launch(TreinoFormActivity.intent(this, treinoId));
            } else if (id == R.id.acao_excluir) {
                DialogoConfirmacao.mostrar(this, R.string.excluir_treino_titulo, R.string.excluir_treino_mensagem,
                        R.string.acao_excluir, this::excluir);
            } else if (id == R.id.acao_realizado) {
                marcarRealizado();
            } else if (id == R.id.acao_compartilhar) {
                compartilhar();
            } else if (id == R.id.acao_agenda) {
                adicionarAgenda();
            } else if (id == R.id.acao_contato) {
                enviarParaContato();
            }
            return true;
        });
        atualizarMenu();

        carregar();
    }

    private void atualizarMenu() {
        Menu menu = toolbar.getMenu();
        boolean pode = atual != null;
        menu.findItem(R.id.acao_editar).setVisible(pode);
        menu.findItem(R.id.acao_excluir).setVisible(pode);
        menu.findItem(R.id.acao_compartilhar).setVisible(pode);
        menu.findItem(R.id.acao_contato).setVisible(pode);
        menu.findItem(R.id.acao_agenda).setVisible(pode && "PLANEJADO".equals(atual.status)
                && !atual.data.isBefore(LocalDate.now()));
        menu.findItem(R.id.acao_realizado).setVisible(pode && "PLANEJADO".equals(atual.status)
                && !atual.data.isAfter(LocalDate.now()));
    }

    private void mostrar(TreinoResposta t) {
        atual = t;
        atualizarMenu();
        titulo.setText(t.titulo);
        situacao.setText(Formatos.statusTreino(this, t.status));
        StringBuilder resumo = new StringBuilder();
        resumo.append(getString(R.string.fmt_linha_data, Formatos.data(t.data))).append('\n');
        resumo.append(getString(R.string.fmt_linha_modalidade, t.modalidade.nome)).append('\n');
        resumo.append(getString(R.string.fmt_linha_duracao, Formatos.minutos(this, t.duracaoMin))).append('\n');
        resumo.append(getString(R.string.fmt_linha_intensidade, Formatos.intensidade(this, t.intensidade)));
        textoResumo.setText(resumo);

        boolean temObs = t.observacoes != null && !t.observacoes.isEmpty();
        tituloObservacoes.setVisibility(temObs ? View.VISIBLE : View.GONE);
        observacoes.setVisibility(temObs ? View.VISIBLE : View.GONE);
        observacoes.setText(t.observacoes);

        listaExercicios.removeAllViews();
        for (ItemResposta i : t.exercicios) {
            View linha = getLayoutInflater().inflate(R.layout.item_exercicio_detalhe, listaExercicios, false);
            TextView nome = linha.findViewById(R.id.nome);
            TextView detalhe = linha.findViewById(R.id.detalhe);
            nome.setText(getString(R.string.fmt_exercicio_nome, i.ordem, i.exercicio.nome));
            detalhe.setText(descreverItem(i));
            listaExercicios.addView(linha);
        }
    }

    private String descreverItem(ItemResposta i) {
        StringBuilder s = new StringBuilder();
        if (i.series != null && i.repeticoes != null) {
            s.append(getString(R.string.fmt_series_repeticoes, i.series, i.repeticoes));
        }
        if (i.cargaKg != null) {
            append(s, getString(R.string.fmt_kg, Formatos.numero(i.cargaKg, 2)));
        }
        if (i.distanciaKm != null) {
            append(s, getString(R.string.fmt_km, Formatos.numero(i.distanciaKm, 2)));
        }
        if (i.tempoSeg != null) {
            append(s, getString(R.string.fmt_minutos_decimal, Formatos.numero(i.tempoSeg / 60.0, 1)));
        }
        return s.toString();
    }

    private static void append(StringBuilder s, String parte) {
        if (s.length() > 0) {
            s.append(" · ");
        }
        s.append(parte);
    }

    private void compartilhar() {
        if (atual == null) {
            return;
        }
        Intent enviar = new Intent(Intent.ACTION_SEND);
        enviar.setType("text/plain");
        enviar.putExtra(Intent.EXTRA_SUBJECT, atual.titulo);
        enviar.putExtra(Intent.EXTRA_TEXT, textoDoTreino());
        startActivity(Intent.createChooser(enviar, getString(R.string.acao_compartilhar)));
    }

    private String textoDoTreino() {
        StringBuilder texto = new StringBuilder();
        texto.append(getString(R.string.compartilhar_cabecalho, atual.titulo, Formatos.data(atual.data))).append('\n');
        texto.append(getString(R.string.fmt_linha_modalidade, atual.modalidade.nome)).append('\n');
        texto.append(getString(R.string.fmt_linha_duracao, Formatos.minutos(this, atual.duracaoMin)));
        for (ItemResposta i : atual.exercicios) {
            texto.append("\n• ").append(i.exercicio.nome);
            String detalhe = descreverItem(i);
            if (!detalhe.isEmpty()) {
                texto.append(": ").append(detalhe);
            }
        }
        texto.append("\n\n").append(getString(R.string.compartilhar_rodape));
        return texto.toString();
    }

    private void adicionarAgenda() {
        if (atual == null) {
            return;
        }
        // evento de dia inteiro precisa ser meia-noite em UTC
        long inicio = atual.data.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long fim = atual.data.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        Intent evento = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, atual.titulo)
                .putExtra(CalendarContract.Events.DESCRIPTION, getString(R.string.agenda_descricao,
                        atual.modalidade.nome, Formatos.minutos(this, atual.duracaoMin),
                        Formatos.intensidade(this, atual.intensidade)))
                .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, fim);
        try {
            startActivity(evento);
        } catch (ActivityNotFoundException e) {
            Mensagens.info(findViewById(android.R.id.content), R.string.agenda_indisponivel);
        }
    }

    private void carregar() {
        progresso.setVisibility(View.VISIBLE);
        FitTrackApi.treino(treinoId, resultado -> {
            progresso.setVisibility(View.INVISIBLE);
            if (resultado.ok()) {
                mostrar(resultado.dados);
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, this::carregar);
            }
        });
    }

    private void marcarRealizado() {
        FitTrackApi.marcarRealizado(treinoId, resultado -> {
            if (resultado.ok()) {
                setResult(RESULT_OK);
                mostrar(resultado.dados);
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, null);
            }
        });
    }

    private void excluir() {
        FitTrackApi.excluirTreino(treinoId, resultado -> {
            if (resultado.ok()) {
                setResult(RESULT_OK);
                finish();
            } else {
                Mensagens.erro(findViewById(android.R.id.content), resultado.erro, null);
            }
        });
    }

    private void enviarParaContato() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            carregarContatos();
        } else {
            pedirPermissaoContatos.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private void carregarContatos() {
        leitorContatos.buscar(new LeitorContatos.Retorno() {
            @Override
            public void sucesso(List<LeitorContatos.Contato> contatos) {
                escolherContato(contatos);
            }

            @Override
            public void falha(Exception erro) {
                Mensagens.info(findViewById(android.R.id.content), R.string.contatos_erro);
            }
        });
    }

    private void escolherContato(List<LeitorContatos.Contato> contatos) {
        if (contatos.isEmpty()) {
            Mensagens.info(findViewById(android.R.id.content), R.string.contatos_vazio);
            return;
        }
        String[] nomes = new String[contatos.size()];
        for (int i = 0; i < contatos.size(); i++) {
            LeitorContatos.Contato c = contatos.get(i);
            nomes[i] = c.nome.isEmpty() ? c.email : c.nome + "\n" + c.email;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.contatos_titulo)
                .setItems(nomes, (d, i) -> enviarEmail(contatos.get(i).email))
                .setNegativeButton(R.string.acao_cancelar, null)
                .show();
    }

    private void enviarEmail(String email) {
        // o Gmail ignora os extras, então vai tudo no mailto
        String endereco = "mailto:" + Uri.encode(email)
                + "?subject=" + Uri.encode(atual.titulo)
                + "&body=" + Uri.encode(textoDoTreino());
        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse(endereco));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{email});
        intent.putExtra(Intent.EXTRA_SUBJECT, atual.titulo);
        intent.putExtra(Intent.EXTRA_TEXT, textoDoTreino());
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Mensagens.info(findViewById(android.R.id.content), R.string.email_indisponivel);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        leitorContatos.encerrar();
    }
}
