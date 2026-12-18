package com.evolucionaar.habittracker;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

// Toque en un hábito del widget: lo marca al instante en el widget y abre la app para guardarlo
public class MarkActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String id = getIntent().getStringExtra("id");
        boolean open = getIntent().getBooleanExtra("q", false);
        if (id != null) {
            if (!open) {
                HabitWidget.prefs(this).edit().putBoolean("m_" + HabitWidget.today() + "_" + id, true).apply();
                HabitWidget.render(this);
            }
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(HabitWidget.SITE + (open ? "?open=" : "?mark=") + Uri.encode(id)))
                .setClass(this, com.google.androidbrowserhelper.trusted.LauncherActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            HabitWidget.refreshLater(this, 45000);
        }
        finish();
    }
}
