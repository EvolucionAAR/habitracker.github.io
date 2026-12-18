package com.evolucionaar.habittracker;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.SystemClock;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Widget de la pantalla de inicio: muestra los hábitos de hoy y permite marcarlos con un toque
public class HabitWidget extends AppWidgetProvider {
    static final String PREF = "habitWidget";
    static final String SITE = "https://evolucionaar.github.io/habitracker.github.io/";
    static final String DOCS = "https://firestore.googleapis.com/v1/projects/habit-tracker-9098e/databases/(default)/documents/widgets/";
    static final String REFRESH = "com.evolucionaar.habittracker.WIDGET_REFRESH";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        render(c);
        fetch(c, goAsync());
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (REFRESH.equals(i.getAction())) { render(c); fetch(c, goAsync()); }
    }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREF, Context.MODE_PRIVATE); }
    static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }

    // Trae la copia de los hábitos guardada por la app (con la llave del widget)
    static void fetch(final Context c, final PendingResult pr) {
        new Thread(() -> {
            try {
                String k = prefs(c).getString("k", null);
                if (k != null) {
                    HttpURLConnection h = (HttpURLConnection) new URL(DOCS + k).openConnection();
                    h.setConnectTimeout(10000); h.setReadTimeout(10000);
                    if (h.getResponseCode() == 200) {
                        InputStream in = h.getInputStream(); ByteArrayOutputStream o = new ByteArrayOutputStream();
                        byte[] b = new byte[4096]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n);
                        String j = new JSONObject(o.toString("UTF-8")).getJSONObject("fields").getJSONObject("j").getString("stringValue");
                        prefs(c).edit().putString("j", j).apply();
                    }
                    h.disconnect();
                }
            } catch (Exception ignored) { }
            render(c);
            if (pr != null) pr.finish();
        }).start();
    }

    static void refreshLater(Context c, long ms) {
        Intent i = new Intent(c, HabitWidget.class).setAction(REFRESH);
        PendingIntent p = PendingIntent.getBroadcast(c, 9, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + ms, p);
    }

    static PendingIntent openApp(Context c, String q, int code) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SITE + q)).setClass(c, com.google.androidbrowserhelper.trusted.LauncherActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void render(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, HabitWidget.class));
        if (ids == null || ids.length == 0) return;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        SharedPreferences p = prefs(c);
        String pkg = c.getPackageName(), t = today();
        v.setOnClickPendingIntent(R.id.title, openApp(c, "", 1));
        v.setOnClickPendingIntent(R.id.refresh, PendingIntent.getBroadcast(c, 2, new Intent(c, HabitWidget.class).setAction(REFRESH), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        JSONArray hs = null; String day = "";
        try { JSONObject o = new JSONObject(p.getString("j", "{}")); hs = o.optJSONArray("h"); day = o.optString("d"); } catch (Exception ignored) { }
        for (int i = 0; i < 8; i++) v.setViewVisibility(c.getResources().getIdentifier("r" + i, "id", pkg), View.GONE);
        if (p.getString("k", null) == null || hs == null || hs.length() == 0) {
            v.setViewVisibility(R.id.empty, View.VISIBLE);
            v.setTextViewText(R.id.empty, p.getString("k", null) == null
                ? "Para ver tus hábitos acá:\nabrí Habit Tracker › Menú › Datos › Widget de Android › Conectar widget"
                : "Cargando tus hábitos…\nSi no aparecen, tocá ⟳");
            v.setOnClickPendingIntent(R.id.empty, openApp(c, "", 3));
            v.setTextViewText(R.id.count, "");
            m.updateAppWidget(ids, v); return;
        }
        v.setViewVisibility(R.id.empty, View.GONE);
        int done = 0, n = Math.min(8, hs.length());
        for (int i = 0; i < n; i++) {
            JSONObject h = hs.optJSONObject(i); if (h == null) continue;
            String id = h.optString("id");
            boolean ok = (t.equals(day) && h.optInt("ok") == 1) || p.getBoolean("m_" + t + "_" + id, false);
            int st = h.optInt("st"); if (!t.equals(day) && !ok) st = 0;
            if (ok) done++;
            int r = c.getResources().getIdentifier("r" + i, "id", pkg), nm = c.getResources().getIdentifier("n" + i, "id", pkg),
                k = c.getResources().getIdentifier("k" + i, "id", pkg), s = c.getResources().getIdentifier("s" + i, "id", pkg);
            v.setViewVisibility(r, View.VISIBLE);
            v.setTextViewText(nm, h.optString("i") + "  " + h.optString("n"));
            v.setTextViewText(k, st > 1 ? "🔥" + st : "");
            v.setTextViewText(s, ok ? "✓" : "○");
            v.setTextColor(s, ok ? 0xFF34D399 : 0xFF9CA3AF);
            v.setTextColor(nm, ok ? 0xFF9CA3AF : 0xFFFFFFFF);
            Intent mk = new Intent(c, MarkActivity.class).putExtra("id", id).putExtra("q", h.optInt("q") == 1 || ok);
            v.setOnClickPendingIntent(r, PendingIntent.getActivity(c, 100 + i, mk, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        v.setTextViewText(R.id.count, done + "/" + n + " hoy");
        m.updateAppWidget(ids, v);
    }
}
