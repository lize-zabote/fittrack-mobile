package org.udesc.fittrack.ui.publico;

import org.udesc.fittrack.data.remote.FitTrackApi;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputLayout;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.Nullable;

import org.udesc.fittrack.R;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.comum.Navegacao;
import org.udesc.fittrack.util.Campos;

public class LoginActivity extends BaseActivity {

    private MaterialButton botaoCriarConta;
    private MaterialButton botaoEntrar;
    private MaterialButton botaoTermos;
    private TextInputLayout campoEmail;
    private TextInputLayout campoSenha;
    private TextView erroGeral;
    private LinearProgressIndicator progresso;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        botaoCriarConta = findViewById(R.id.botaoCriarConta);
        botaoEntrar = findViewById(R.id.botaoEntrar);
        botaoTermos = findViewById(R.id.botaoTermos);
        campoEmail = findViewById(R.id.campoEmail);
        campoSenha = findViewById(R.id.campoSenha);
        erroGeral = findViewById(R.id.erroGeral);
        progresso = findViewById(R.id.progresso);

        if (getIntent().getBooleanExtra(EXTRA_SESSAO_EXPIRADA, false) && savedInstanceState == null) {
            mostrarErroGeral(getString(R.string.erro_sessao_expirada));
        }

        botaoEntrar.setOnClickListener(v -> entrar());
        campoSenha.getEditText().setOnEditorActionListener((v, acao, ev) -> {
            if (acao == EditorInfo.IME_ACTION_DONE) {
                entrar();
                return true;
            }
            return false;
        });
        botaoCriarConta.setOnClickListener(v -> startActivity(new Intent(this, CadastroActivity.class)));
        botaoTermos.setOnClickListener(v -> startActivity(new Intent(this, TermosActivity.class)));

    }

    private void entrar() {
        Campos.limpar(campoEmail, campoSenha);
        erroGeral.setVisibility(View.GONE);
        String email = Campos.texto(campoEmail);
        String senha = Campos.texto(campoSenha);
        boolean valido = true;
        if (email.isEmpty()) {
            Campos.erro(campoEmail, getString(R.string.erro_informe_email));
            valido = false;
        }
        if (senha.isEmpty()) {
            Campos.erro(campoSenha, getString(R.string.erro_informe_senha));
            valido = false;
        }
        if (valido) {
            progresso.setVisibility(View.VISIBLE);
            botaoEntrar.setEnabled(false);
            FitTrackApi.login(email, senha, resultado -> {
                progresso.setVisibility(View.INVISIBLE);
                botaoEntrar.setEnabled(true);
                if (resultado.ok()) {
                    Navegacao.abrirInicial(this);
                } else {
                    mostrarErroGeral(resultado.erro.texto(this));
                }
            });
        }
    }

    private void mostrarErroGeral(String texto) {
        erroGeral.setText(texto);
        erroGeral.setVisibility(View.VISIBLE);
    }

    @Override
    protected boolean exigeSessao() {
        return false;
    }
}
