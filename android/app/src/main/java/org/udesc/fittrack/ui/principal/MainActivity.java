package org.udesc.fittrack.ui.principal;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.ui.comum.BaseActivity;
import org.udesc.fittrack.ui.publico.SplashActivity;

public class MainActivity extends BaseActivity {

    private BottomNavigationView navegacao;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.estaAutenticado() || Sessao.usuario() == null) {
            Sessao.encerrar();
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        setContentView(R.layout.activity_main);
        navegacao = findViewById(R.id.navegacao);
        toolbar = findViewById(R.id.toolbar);

        navegacao.setOnItemSelectedListener(item -> {
            mostrar(item.getItemId());
            return true;
        });
        if (savedInstanceState == null) {
            navegacao.setSelectedItemId(R.id.nav_painel);
        } else {
            toolbar.setTitle(tituloDe(navegacao.getSelectedItemId()));
        }
    }

    private void mostrar(int itemId) {
        Fragment fragmento;
        if (itemId == R.id.nav_treinos) {
            fragmento = new TreinosFragment();
        } else if (itemId == R.id.nav_metas) {
            fragmento = new MetasFragment();
        } else if (itemId == R.id.nav_perfil) {
            fragmento = new PerfilFragment();
        } else {
            fragmento = new PainelFragment();
        }
        toolbar.setTitle(tituloDe(itemId));
        getSupportFragmentManager().beginTransaction().replace(R.id.conteudo, fragmento).commit();
    }

    private int tituloDe(int itemId) {
        if (itemId == R.id.nav_treinos) return R.string.nav_treinos;
        if (itemId == R.id.nav_metas) return R.string.nav_metas;
        if (itemId == R.id.nav_perfil) return R.string.nav_perfil;
        return R.string.nav_painel;
    }
}
