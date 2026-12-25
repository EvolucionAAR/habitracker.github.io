package com.evolucionaar.habittracker;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

// Avisos de cada hábito a su hora, aunque la app esté cerrada (usa la copia que sube la app para el widget)
public class Reminders extends BroadcastReceiver {
    static final String CH = "recordatorios";

    // Programa el próximo aviso de cada hábito que tenga hora
    static void schedule(Context c) {
        try {
            SharedPreferences p = HabitWidget.prefs(c);
            JSONObject o = new JSONObject(p.getString("j", "{}"));
            JSONArray r = o.optJSONArray("r");
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            // Cancela los avisos anteriores
            String old = p.getString("remIds", "");
            for (String id : old.split(",")) if (!id.isEmpty()) am.cancel(pi(c, id, "", "", ""));
            StringBuilder ids = new StringBuilder();
            if (r != null) for (int i = 0; i < r.length(); i++) {
                JSONObject h = r.optJSONObject(i); if (h == null) continue;
                String id = h.optString("id"), t = h.optString("t");
                if (!t.matches("\\d{2}:\\d{2}")) continue;
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(t.substring(0, 2)));
                cal.set(Calendar.MINUTE, Integer.parseInt(t.substring(3, 5)));
                cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
                if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_MONTH, 1);
                PendingIntent pi = pi(c, id, h.optString("n"), h.optString("i"), t);
                if (Build.VERSION.SDK_INT >= 23) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                else am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                ids.append(id).append(',');
            }
            p.edit().putString("remIds", ids.toString()).apply();
        } catch (Exception ignored) { }
    }

    static PendingIntent pi(Context c, String id, String n, String ic, String t) {
        Intent i = new Intent(c, Reminders.class).setAction("com.evolucionaar.habittracker.REMIND." + id)
            .putExtra("id", id).putExtra("n", n).putExtra("i", ic).putExtra("t", t);
        return PendingIntent.getBroadcast(c, ("rem" + id).hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onReceive(Context c, Intent in) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(in.getAction())) { schedule(c); return; }
        String id = in.getStringExtra("id");
        if (id == null) return;
        try {
            // Si ya lo marcaste hoy (o hoy no toca), no avisa
            SharedPreferences p = HabitWidget.prefs(c);
            JSONObject o = new JSONObject(p.getString("j", "{}"));
            String t = HabitWidget.today(), day = o.optString("d");
            boolean skip = false;
            JSONArray hs = o.optJSONArray("h");
            if (hs != null) for (int i = 0; i < hs.length(); i++) { JSONObject h = hs.optJSONObject(i); if (h != null && id.equals(h.optString("id"))) { String st = HabitWidget.state(p, t, day, h); if (!st.isEmpty()) skip = true; } }
            JSONArray r = o.optJSONArray("r");
            if (r != null) for (int i = 0; i < r.length(); i++) { JSONObject h = r.optJSONObject(i); if (h != null && id.equals(h.optString("id"))) { JSONArray wd = h.optJSONArray("wd"); if (wd != null) { int dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1; boolean ok = false; for (int k = 0; k < wd.length(); k++) if (wd.optInt(k) == dow) ok = true; if (!ok) skip = true; } } }
            if (!skip) show(c, id, in.getStringExtra("n"), in.getStringExtra("i"));
        } catch (Exception ignored) { }
        schedule(c); // programa el de mañana
        HabitWidget.fetch(c.getApplicationContext(), null);
    }

    static void show(Context c, String id, String n, String ic) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CH, "Recordatorios de hábitos", NotificationManager.IMPORTANCE_DEFAULT));
        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(HabitWidget.SITE + "?open=" + Uri.encode(id)))
            .setClass(c, com.google.androidbrowserhelper.trusted.LauncherActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent cp = PendingIntent.getActivity(c, ("open" + id).hashCode(), open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent mk = new Intent(c, MarkActivity.class).putExtra("id", id).putExtra("q", false).putExtra("next", "done");
        PendingIntent mp = PendingIntent.getActivity(c, ("mk" + id).hashCode(), mk, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        android.app.Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new android.app.Notification.Builder(c, CH) : new android.app.Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle((ic != null ? ic + " " : "") + (n != null ? n : "Tu hábito"))
            .setContentText("Es la hora de tu hábito. ¡Vos podés!")
            .setContentIntent(cp).setAutoCancel(true)
            .addAction(0, "✓ Ya lo hice", mp);
        try { nm.notify(("n" + id).hashCode(), b.build()); } catch (SecurityException ignored) { }
    }
}
