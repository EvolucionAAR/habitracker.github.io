package com.evolucionaar.habittracker;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

// "Conectar widget" desde la app: guarda la llave secreta del widget en el celular
public class PairActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Uri u = getIntent().getData();
        String k = u != null ? u.getQueryParameter("k") : null;
        if (k != null && k.matches("[a-f0-9]{20,64}")) {
            HabitWidget.prefs(this).edit().putString("k", k).remove("j").apply();
            HabitWidget.fetch(getApplicationContext(), null);
            Toast.makeText(this, "✓ Widget conectado. Agregalo desde la pantalla de inicio › Widgets › Habit Tracker", Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
