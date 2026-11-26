package org.udesc.fittrack.ui.comum;

import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.ui.publico.LoginActivity;

public abstract class BaseActivity extends AppCompatActivity {

    public static final String EXTRA_SESSAO_EXPIRADA = "sessao_expirada";

    @Override
    protected void onResume() {
        super.onResume();
        if (exigeSessao()) {
            Sessao.quandoExpirar(this::irParaLogin);
            if (!Sessao.estaAutenticado()) {
                irParaLogin();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Sessao.quandoExpirar(null);
    }

    protected boolean exigeSessao() {
        return true;
    }

    private void irParaLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra(EXTRA_SESSAO_EXPIRADA, true);
        startActivity(intent);
    }

    protected void configurarToolbar(MaterialToolbar toolbar, boolean comVoltar) {
        if (comVoltar) {
            toolbar.setNavigationIcon(R.drawable.ic_voltar);
            toolbar.setNavigationContentDescription(R.string.acao_voltar);
            toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }
    }
}
