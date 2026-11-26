package org.udesc.fittrack.data.local;

import android.content.ContentResolver;
import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract.CommonDataKinds.Email;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class LeitorContatos {

    public static class Contato {
        public final String nome;
        public final String email;

        public Contato(String nome, String email) {
            this.nome = nome;
            this.email = email;
        }
    }

    public interface Retorno {
        void sucesso(List<Contato> contatos);

        void falha(Exception erro);
    }

    private static final String[] COLUNAS = { Email.DISPLAY_NAME_PRIMARY, Email.ADDRESS };

    private final ContentResolver resolver;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    public LeitorContatos(ContentResolver resolver) {
        this.resolver = resolver;
    }

    public Future<?> buscar(Retorno retorno) {
        return executor.submit(() -> {
            try {
                List<Contato> contatos = consultar();
                principal.post(() -> retorno.sucesso(contatos));
            } catch (Exception e) {
                principal.post(() -> retorno.falha(e));
            }
        });
    }

    private List<Contato> consultar() {
        List<Contato> contatos = new ArrayList<>();
        try (Cursor cursor = resolver.query(Email.CONTENT_URI, COLUNAS, null, null,
                Email.DISPLAY_NAME_PRIMARY + " COLLATE LOCALIZED ASC")) {
            if (cursor == null) {
                return contatos;
            }
            int colunaNome = cursor.getColumnIndexOrThrow(Email.DISPLAY_NAME_PRIMARY);
            int colunaEmail = cursor.getColumnIndexOrThrow(Email.ADDRESS);
            while (cursor.moveToNext()) {
                String email = cursor.getString(colunaEmail);
                if (email != null && !email.trim().isEmpty()) {
                    String nome = cursor.getString(colunaNome);
                    contatos.add(new Contato(nome == null ? "" : nome.trim(), email.trim()));
                }
            }
        }
        return contatos;
    }

    public void encerrar() {
        executor.shutdownNow();
        principal.removeCallbacksAndMessages(null);
    }
}
