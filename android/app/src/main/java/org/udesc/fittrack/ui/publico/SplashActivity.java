package org.udesc.fittrack.ui.publico;

import com.google.android.material.button.MaterialButton;
import org.udesc.fittrack.R;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.comum.Navegacao;

public class SplashActivity extends BaseActivity {

    private MaterialButton botaoCriarConta;
    private MaterialButton botaoEntrar;
    private MaterialButton botaoTermos;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Sessao.estaAutenticado()) {
            Navegacao.abrirInicial(this);
            finish();
            return;
        }
        Sessao.encerrar(); // token expirado ou ausente
        setContentView(R.layout.activity_splash);
        botaoCriarConta = findViewById(R.id.botaoCriarConta);
        botaoEntrar = findViewById(R.id.botaoEntrar);
        botaoTermos = findViewById(R.id.botaoTermos);
        botaoEntrar.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
        botaoCriarConta.setOnClickListener(v -> startActivity(new Intent(this, CadastroActivity.class)));
        botaoTermos.setOnClickListener(v -> startActivity(new Intent(this, TermosActivity.class)));
    }

    @Override
    protected boolean exigeSessao() {
        return false;
    }
}
