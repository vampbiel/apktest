package com.gabrielmaria.amor;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private Switch master, day, night;
    private View cardDay, cardNight;
    private TextView nextText, warnNotif, emptyText;
    private LinearLayout historyList;
    private boolean binding = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        master = findViewById(R.id.masterSwitch);
        day = findViewById(R.id.switchDay);
        night = findViewById(R.id.switchNight);
        cardDay = findViewById(R.id.cardDay);
        cardNight = findViewById(R.id.cardNight);
        nextText = findViewById(R.id.nextText);
        warnNotif = findViewById(R.id.warnNotif);
        emptyText = findViewById(R.id.emptyText);
        historyList = findViewById(R.id.historyList);

        ((TextView) findViewById(R.id.msgDay)).setText(Amor.TARDE.message);
        ((TextView) findViewById(R.id.msgNight)).setText(Amor.MADRUGADA.message);

        master.setOnCheckedChangeListener((v, on) -> {
            if (binding) return;
            Amor.setMasterOn(this, on);
            Amor.scheduleAll(this);
            refresh();
        });
        day.setOnCheckedChangeListener((v, on) -> {
            if (binding) return;
            Amor.setSlotOn(this, Amor.TARDE, on);
            Amor.scheduleAll(this);
            refresh();
        });
        night.setOnCheckedChangeListener((v, on) -> {
            if (binding) return;
            Amor.setSlotOn(this, Amor.MADRUGADA, on);
            Amor.scheduleAll(this);
            refresh();
        });

        findViewById(R.id.testButton).setOnClickListener(v -> {
            Amor.notifyMessage(this, Amor.TARDE, true);
            Toast.makeText(this, "Enviei uma notificação de teste 💙", Toast.LENGTH_SHORT).show();
        });
        warnNotif.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(i);
        });
        findViewById(R.id.batteryLink).setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                Toast.makeText(this, "Procure por Gabriel&Maria e escolha \"Não otimizar\"", Toast.LENGTH_LONG).show();
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "Abra as configurações de bateria do celular e libere este app.", Toast.LENGTH_LONG).show();
            }
        });

        askNotificationPermission();
        Amor.scheduleAll(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        refresh();
    }

    private void refresh() {
        boolean masterOn = Amor.masterOn(this);
        binding = true;
        master.setChecked(masterOn);
        day.setChecked(Amor.slotOn(this, Amor.TARDE));
        night.setChecked(Amor.slotOn(this, Amor.MADRUGADA));
        binding = false;

        day.setEnabled(masterOn);
        night.setEnabled(masterOn);
        cardDay.setAlpha(masterOn ? 1f : 0.55f);
        cardNight.setAlpha(masterOn ? 1f : 0.55f);

        nextText.setText(nextMessageText());
        NotificationManager nm = getSystemService(NotificationManager.class);
        warnNotif.setVisibility(nm.areNotificationsEnabled() ? View.GONE : View.VISIBLE);
        renderHistory();
    }

    private String nextMessageText() {
        long best = Long.MAX_VALUE;
        Amor.Slot bestSlot = null;
        for (Amor.Slot s : Amor.SLOTS) {
            if (!Amor.active(this, s)) continue;
            long t = Amor.nextTime(s);
            if (t < best) {
                best = t;
                bestSlot = s;
            }
        }
        if (bestSlot == null) return "Pausadas. Ligue para voltar a receber.";
        Calendar now = Calendar.getInstance();
        Calendar next = Calendar.getInstance();
        next.setTimeInMillis(best);
        boolean sameDay = now.get(Calendar.YEAR) == next.get(Calendar.YEAR)
                && now.get(Calendar.DAY_OF_YEAR) == next.get(Calendar.DAY_OF_YEAR);
        return "Próxima mensagem: " + (sameDay ? "hoje" : "amanhã") + " às " + bestSlot.label;
    }

    private void renderHistory() {
        historyList.removeAllViews();
        List<JSONObject> items = Amor.history(this);
        emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, dd/MM/yyyy 'às' HH:mm", new Locale("pt", "BR"));
        for (JSONObject item : items) {
            View row = getLayoutInflater().inflate(R.layout.item_history, historyList, false);
            Amor.Slot s = Amor.slotById(item.optInt("s"));
            ((TextView) row.findViewById(R.id.itemEmoji)).setText(s != null ? s.emoji : "💙");
            ((TextView) row.findViewById(R.id.itemMessage)).setText(item.optString("m"));
            ((TextView) row.findViewById(R.id.itemWhen)).setText(fmt.format(new Date(item.optLong("t"))));
            historyList.addView(row);
        }
    }
}
