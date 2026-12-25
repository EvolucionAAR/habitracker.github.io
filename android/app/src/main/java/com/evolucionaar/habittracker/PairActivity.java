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
            Toast.makeText(this, "✓ Widget y avisos conectados. Agregá el widget desde la pantalla de inicio › Widgets › Habit Tracker", Toast.LENGTH_LONG).show();
            // Android 13+: pedir permiso para mostrar los avisos de los hábitos
            if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7);
                return;
            }
        }
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) { finish(); }
}
