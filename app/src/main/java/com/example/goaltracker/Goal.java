package com.example.goalbuddy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText goalInput;
    private Button addGoalBtn;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        goalInput = findViewById(R.id.goalInput);
        addGoalBtn = findViewById(R.id.addGoalBtn);

        tts = new TextToSpeech(this, status -> {
            if(status != TextToSpeech.ERROR){
                tts.setLanguage(Locale.US);
            }
        });

        addGoalBtn.setOnClickListener(v -> {
            String goal = goalInput.getText().toString().trim();
            if(!goal.isEmpty()){
                // Play bounce animation
                Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
                addGoalBtn.startAnimation(bounce);

                // Play sound
                MediaPlayer mp = MediaPlayer.create(this, R.raw.ding);
                mp.start();

                // Speak goal
                speak("Goal added: " + goal);

                // Schedule reminder
                scheduleReminder(goal);

            } else {
                Toast.makeText(MainActivity.this, "Enter a goal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void speak(String message){
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    private void scheduleReminder(String goal){
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("goal", goal);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        long triggerTime = System.currentTimeMillis() + 60000; // Reminder after 1 min for testing
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);

        Toast.makeText(this, "Reminder set for your goal!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        if(tts != null){
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
          }
package com.example.goalbuddy;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.speech.tts.TextToSpeech;
import android.widget.Toast;
import java.util.Locale;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String goal = intent.getStringExtra("goal");
        Toast.makeText(context, "Reminder: " + goal, Toast.LENGTH_LONG).show();

        TextToSpeech tts = new TextToSpeech(context, status -> {
            if(status != TextToSpeech.ERROR){
                tts.setLanguage(Locale.US);
                tts.speak("Reminder for your goal: " + goal, TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });
    }
  }
