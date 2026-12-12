package com.gabrielmaria.amor;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Recebe o alarme das mensagens e também reagenda tudo após reinício, atualização ou mudança de hora/fuso. */
public class AmorReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Amor.ACTION_ALARM.equals(intent.getAction())) {
            Amor.onAlarm(context, intent.getIntExtra(Amor.EXTRA_SLOT, -1));
        } else {
            Amor.scheduleAll(context);
        }
    }
}
