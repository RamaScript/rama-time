package com.ramascript.ramatime;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.ramascript.ramatime.databinding.ActivityVibeBinding;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

public class VibeActivity extends AppCompatActivity {

    private ActivityVibeBinding binding;
    private TimePicker startTimePicker, endTimePicker;
    private CheckBox checkMonday, checkTuesday, checkWednesday, checkThursday, checkFriday, checkSaturday, checkSunday;
    private AppCompatButton btnSetSchedule;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize View Binding
        binding = ActivityVibeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize views
        startTimePicker = binding.startTimePicker;
        endTimePicker = binding.endTimePicker;
        checkMonday = binding.checkMonday;
        checkTuesday = binding.checkTuesday;
        checkWednesday = binding.checkWednesday;
        checkThursday = binding.checkThursday;
        checkFriday = binding.checkFriday;
        checkSaturday = binding.checkSaturday;
        checkSunday = binding.checkSunday;
        btnSetSchedule = binding.btnSetSchedule;

        // Set OnClickListener for the button
        btnSetSchedule.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSchedule();
            }
        });
    }

    private void saveSchedule() {
        // Get selected start and end times
        int startHour = startTimePicker.getHour();
        int startMinute = startTimePicker.getMinute();

        // Create a set to hold selected days
        Set<String> selectedDays = new HashSet<>();
        if (checkMonday.isChecked()) selectedDays.add("Monday");
        if (checkTuesday.isChecked()) selectedDays.add("Tuesday");
        if (checkWednesday.isChecked()) selectedDays.add("Wednesday");
        if (checkThursday.isChecked()) selectedDays.add("Thursday");
        if (checkFriday.isChecked()) selectedDays.add("Friday");
        if (checkSaturday.isChecked()) selectedDays.add("Saturday");
        if (checkSunday.isChecked()) selectedDays.add("Sunday");

        // Store the values in SharedPreferences
        SharedPreferences preferences = getSharedPreferences("VibeSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("startHour", startHour);
        editor.putInt("startMinute", startMinute);
        editor.putStringSet("selectedDays", selectedDays);
        editor.apply();

        // Set alarm
        setAlarm(startHour, startMinute, selectedDays);

        // Show a confirmation message
        Toast.makeText(this, "Schedule set successfully!", Toast.LENGTH_SHORT).show();
    }

    private void setAlarm(int hour, int minute, Set<String> selectedDays) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            Intent intent = new Intent(this, VibrationReceiver.class);
            intent.putExtra("selectedDays", selectedDays.toArray(new String[0])); // Pass selected days to receiver

            // Set the time for the alarm
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);

            // Create a pending intent with FLAG_IMMUTABLE for API 31+
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Set the alarm
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Error setting alarm: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
