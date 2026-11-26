package org.udesc.fittrack.ui.publico;

import org.udesc.fittrack.data.remote.FitTrackApi;
import android.widget.TextView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputLayout;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.remote.ApiModelos.CadastroRequest;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.comum.Navegacao;
import org.udesc.fittrack.util.Campos;

import java.util.HashMap;
import java.util.Map;

public class CadastroActivity extends BaseActivity {

    private MaterialCheckBox aceiteTermos;
    private MaterialButton botaoCriar;
    private MaterialButton botaoTermos;
    private TextInputLayout campoConfirmacao;
    private TextInputLayout campoEmail;
    private TextInputLayout campoNome;
    private TextInputLayout campoSenha;
    private MaterialCheckBox consentimento;
    private TextView erroGeral;
    private LinearProgressIndicator progresso;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);
        aceiteTermos = findViewById(R.id.aceiteTermos);
        botaoCriar = findViewById(R.id.botaoCriar);
        botaoTermos = findViewById(R.id.botaoTermos);
        campoConfirmacao = findViewById(R.id.campoConfirmacao);
        campoEmail = findViewById(R.id.campoEmail);
        campoNome = findViewById(R.id.campoNome);
        campoSenha = findViewById(R.id.campoSenha);
        consentimento = findViewById(R.id.consentimento);
        erroGeral = findViewById(R.id.erroGeral);
        progresso = findViewById(R.id.progresso);
        toolbar = findViewById(R.id.toolbar);
        configurarToolbar(toolbar, true);

        // só habilita o botão com os dois aceites marcados
        View.OnClickListener atualizarBotao = v -> botaoCriar.setEnabled(
                aceiteTermos.isChecked() && consentimento.isChecked());
        aceiteTermos.setOnClickListener(atualizarBotao);
        consentimento.setOnClickListener(atualizarBotao);
        atualizarBotao.onClick(null);

        botaoTermos.setOnClickListener(v -> startActivity(new Intent(this, TermosActivity.class)));
        botaoCriar.setOnClickListener(v -> criar());

    }

    private void criar() {
        Campos.limpar(campoNome, campoEmail, campoSenha, campoConfirmacao);
        erroGeral.setVisibility(View.GONE);

        boolean valido = true;
        String nome = Campos.texto(campoNome);
        String email = Campos.texto(campoEmail);
        String senha = Campos.texto(campoSenha);
        String confirmacao = Campos.texto(campoConfirmacao);
        if (nome.isEmpty()) { Campos.erro(campoNome, getString(R.string.erro_informe_nome)); valido = false; }
        if (email.isEmpty()) { Campos.erro(campoEmail, getString(R.string.erro_informe_email)); valido = false; }
        if (senha.isEmpty()) { Campos.erro(campoSenha, getString(R.string.erro_informe_senha)); valido = false; }
        if (!senha.isEmpty() && !senha.equals(confirmacao)) {
            Campos.erro(campoConfirmacao, getString(R.string.erro_senhas_diferentes));
            valido = false;
        }
        if (!valido) {
            return;
        }

        CadastroRequest corpo = new CadastroRequest();
        corpo.nome = nome;
        corpo.email = email;
        corpo.senha = senha;
        corpo.confirmacaoSenha = confirmacao;
        corpo.aceiteTermos = aceiteTermos.isChecked();
        corpo.consentimentoDadosSaude = consentimento.isChecked();
        progresso.setVisibility(View.VISIBLE);
        botaoCriar.setEnabled(false);
        FitTrackApi.cadastro(corpo, resultado -> {
            progresso.setVisibility(View.INVISIBLE);
            botaoCriar.setEnabled(aceiteTermos.isChecked() && consentimento.isChecked());
            if (resultado.ok()) {
                Navegacao.abrirInicial(this);
                return;
            }
            Map<String, TextInputLayout> campos = new HashMap<>();
            campos.put("nome", campoNome);
            campos.put("email", campoEmail);
            campos.put("senha", campoSenha);
            campos.put("confirmacaoSenha", campoConfirmacao);
            if (!Campos.aplicarErros(resultado.erro, campos)) {
                erroGeral.setText(resultado.erro.texto(this));
                erroGeral.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected boolean exigeSessao() {
        return false;
    }
}
