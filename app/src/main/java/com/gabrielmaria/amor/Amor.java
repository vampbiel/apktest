package com.gabrielmaria.amor;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Regras do app: horários, mensagens, agendamento, notificação e histórico. */
final class Amor {
    private Amor() {}

    static final String ACTION_ALARM = "com.gabrielmaria.amor.ALARM";
    static final String EXTRA_SLOT = "slot";
    private static final String PREFS = "amor";
    private static final int MAX_HISTORY = 300;

    static final class Slot {
        final int id, hour, minute;
        final String label, emoji, name, message;

        Slot(int id, int hour, int minute, String label, String emoji, String name, String message) {
            this.id = id;
            this.hour = hour;
            this.minute = minute;
            this.label = label;
            this.emoji = emoji;
            this.name = name;
            this.message = message;
        }

        String channelId() {
            return "amor_" + id;
        }
    }

    // >>> Para mudar horários ou mensagens, edite só estas duas linhas <<<
    static final Slot TARDE = new Slot(1, 16, 47, "16:47", "☀️", "Tarde", "16:47 eu te amo porque tu é tu. 💙");
    static final Slot MADRUGADA = new Slot(2, 4, 47, "04:47", "🌙", "Madrugada", "4:47 eu te amo porque tu é tu. 💙");
    static final Slot[] SLOTS = {TARDE, MADRUGADA};

    static Slot slotById(int id) {
        for (Slot s : SLOTS) if (s.id == id) return s;
        return null;
    }

    // ------------------------------------------------------------ preferências
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean masterOn(Context c) {
        return prefs(c).getBoolean("master", true);
    }

    static void setMasterOn(Context c, boolean on) {
        prefs(c).edit().putBoolean("master", on).apply();
    }

    static boolean slotOn(Context c, Slot s) {
        return prefs(c).getBoolean("slot_" + s.id, true);
    }

    static void setSlotOn(Context c, Slot s, boolean on) {
        prefs(c).edit().putBoolean("slot_" + s.id, on).apply();
    }

    static boolean active(Context c, Slot s) {
        return masterOn(c) && slotOn(c, s);
    }

    // ------------------------------------------------------------ agendamento
    /** Próximo momento (no fuso do celular) em que este horário vai tocar. */
    static long nextTime(Slot s) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, s.hour);
        cal.set(Calendar.MINUTE, s.minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }

    private static PendingIntent alarmIntent(Context c, Slot s) {
        Intent intent = new Intent(c, AmorReceiver.class)
                .setAction(ACTION_ALARM)
                .putExtra(EXTRA_SLOT, s.id);
        return PendingIntent.getBroadcast(c, s.id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c, Slot s) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarmIntent(c, s);
        if (!active(c, s)) {
            am.cancel(pi);
            return;
        }
        long at = nextTime(s);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); // sem permissão: horário aproximado
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static void scheduleAll(Context c) {
        for (Slot s : SLOTS) schedule(c, s);
    }

    /** Chamado quando o alarme dispara. */
    static void onAlarm(Context c, int slotId) {
        Slot s = slotById(slotId);
        if (s == null) return;
        if (active(c, s)) {
            addHistory(c, s);
            notifyMessage(c, s, false);
        }
        schedule(c, s); // agenda o de amanhã
    }

    // ------------------------------------------------------------ notificação
    static void notifyMessage(Context c, Slot s, boolean test) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(
                s.channelId(), "Mensagem da " + s.name.toLowerCase() + " (" + s.label + ")",
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("A mensagem de amor das " + s.label);
        nm.createNotificationChannel(channel);

        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(c, s.channelId())
                .setSmallIcon(R.drawable.ic_heart)
                .setColor(0xFF2B59C3)
                .setContentTitle(test ? "Gabriel&Maria 💙 (teste)" : "Gabriel&Maria 💙")
                .setContentText(s.message)
                .setStyle(new Notification.BigTextStyle().bigText(s.message))
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
        nm.notify((int) (System.currentTimeMillis() / 1000), n);
    }

    // ------------------------------------------------------------ histórico
    static void addHistory(Context c, Slot s) {
        try {
            JSONArray arr = new JSONArray(prefs(c).getString("history", "[]"));
            arr.put(new JSONObject()
                    .put("t", System.currentTimeMillis())
                    .put("s", s.id)
                    .put("m", s.message));
            if (arr.length() > MAX_HISTORY) {
                JSONArray trimmed = new JSONArray();
                for (int i = arr.length() - MAX_HISTORY; i < arr.length(); i++) trimmed.put(arr.get(i));
                arr = trimmed;
            }
            prefs(c).edit().putString("history", arr.toString()).commit();
        } catch (JSONException e) {
            // histórico corrompido: ignora
        }
    }

    /** Mensagens já recebidas, da mais recente para a mais antiga. */
    static List<JSONObject> history(Context c) {
        List<JSONObject> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs(c).getString("history", "[]"));
            for (int i = arr.length() - 1; i >= 0; i--) out.add(arr.getJSONObject(i));
        } catch (JSONException e) {
            // ignora
        }
        return out;
    }
}
