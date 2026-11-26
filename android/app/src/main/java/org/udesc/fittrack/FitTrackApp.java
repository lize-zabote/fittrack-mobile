package org.udesc.fittrack;

import android.app.Application;

import org.udesc.fittrack.data.local.Sessao;

public class FitTrackApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Sessao.iniciar(this);
    }
}
