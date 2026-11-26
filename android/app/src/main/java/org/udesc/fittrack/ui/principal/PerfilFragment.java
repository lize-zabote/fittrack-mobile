package org.udesc.fittrack.ui.principal;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import org.udesc.fittrack.R;
import org.udesc.fittrack.data.local.Sessao;
import org.udesc.fittrack.data.remote.ApiModelos.UsuarioResposta;
import org.udesc.fittrack.ui.publico.SplashActivity;
import org.udesc.fittrack.ui.publico.TermosActivity;

public class PerfilFragment extends Fragment {

    private TextView nome;
    private TextView email;
    private MaterialButton botaoTermos;
    private MaterialButton botaoSair;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        View raiz = inflater.inflate(R.layout.fragment_perfil, container, false);
        nome = raiz.findViewById(R.id.nome);
        email = raiz.findViewById(R.id.email);
        botaoTermos = raiz.findViewById(R.id.botaoTermos);
        botaoSair = raiz.findViewById(R.id.botaoSair);
        return raiz;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        UsuarioResposta u = Sessao.usuario();
        if (u != null) {
            nome.setText(u.nome);
            email.setText(u.email);
        }
        botaoTermos.setOnClickListener(v -> startActivity(new Intent(requireContext(), TermosActivity.class)));
        botaoSair.setOnClickListener(v -> sair());
    }

    private void sair() {
        Sessao.encerrar();
        Intent intent = new Intent(requireContext(), SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}
