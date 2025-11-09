package com.ramascript.ramatime;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.VibrationEffect;
import android.os.Vibrator;

import java.util.Calendar;

public class VibrationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String[] selectedDays = intent.getStringArrayExtra("selectedDays");
        if (isTodayInSelectedDays(selectedDays)) {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null) {
                // Vibrate for 500 milliseconds
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        }
    }

    private boolean isTodayInSelectedDays(String[] selectedDays) {
        // Get the current day of the week
        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        // Convert dayOfWeek to string representation
        String today = "";
        switch (dayOfWeek) {
            case Calendar.MONDAY: today = "Monday"; break;
            case Calendar.TUESDAY: today = "Tuesday"; break;
            case Calendar.WEDNESDAY: today = "Wednesday"; break;
            case Calendar.THURSDAY: today = "Thursday"; break;
            case Calendar.FRIDAY: today = "Friday"; break;
            case Calendar.SATURDAY: today = "Saturday"; break;
            case Calendar.SUNDAY: today = "Sunday"; break;
        }

        // Check if today is in selected days
        for (String day : selectedDays) {
            if (day.equalsIgnoreCase(today)) {
                return true;
            }
        }
        return false;
    }
}
