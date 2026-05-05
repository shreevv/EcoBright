package com.example.ecobright;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AuraActivity extends AppCompatActivity {

    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 4101;
    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";
    private static final String PREF_SELECTED_SOUND_KEY = "selected_sound_key";
    private static final String NODE_USERS = "users";
    private static final String NODE_ENVIRONMENT_LOGS = "environmentLogs";

    private final Handler noiseHandler = new Handler(Looper.getMainLooper());
    private final Runnable noiseRunnable = new Runnable() {
        @Override
        public void run() {
            updateNoiseUi();
            noiseHandler.postDelayed(this, 1000L);
        }
    };

    private final List<Integer> soundResources = new ArrayList<>();
    private final List<Integer> soundNames = new ArrayList<>();

    private TextView textViewNoiseValue;
    private TextView textViewNoiseStatus;
    private TextView textViewCurrentSound;
    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private int currentSoundIndex;
    private boolean isRecorderPrepared;
    private SharedPreferences sharedPreferences;
    private DatabaseReference firebaseDatabaseReference;
    private String currentUserId;
    private long lastSavedNoiseLogAt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aura);

        textViewNoiseValue = findViewById(R.id.tv_aura_noise_value);
        textViewNoiseStatus = findViewById(R.id.tv_aura_noise_status);
        textViewCurrentSound = findViewById(R.id.tv_aura_current_sound);
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
        }

        prepareSoundList();
        syncCurrentSoundIndex();
        setupButtons();
        updateSelectedSoundUi();
    }

    private void prepareSoundList() {
        soundResources.add(R.raw.ambient_rain);
        soundNames.add(R.string.sound_rain);
        soundResources.add(R.raw.ambient_forest);
        soundNames.add(R.string.sound_forest);
        soundResources.add(R.raw.ambient_cafe);
        soundNames.add(R.string.sound_cafe);
        soundResources.add(R.raw.ambient_ocean);
        soundNames.add(R.string.sound_ocean);
        soundResources.add(R.raw.ambient_bonfire);
        soundNames.add(R.string.sound_bonfire);
        soundResources.add(R.raw.ambient_pure_white);
        soundNames.add(R.string.sound_white_noise);
    }

    private void setupButtons() {
        ImageButton buttonPrevious = findViewById(R.id.btn_aura_previous_sound);
        ImageButton buttonNext = findViewById(R.id.btn_aura_next_sound);
        ImageButton buttonPlay = findViewById(R.id.btn_aura_play);
        ImageButton buttonPause = findViewById(R.id.btn_aura_pause);
        ImageButton buttonStop = findViewById(R.id.btn_aura_stop);

        if (buttonPrevious != null) {
            buttonPrevious.setOnClickListener(view -> switchSound(-1));
        }

        if (buttonNext != null) {
            buttonNext.setOnClickListener(view -> switchSound(1));
        }

        if (buttonPlay != null) {
            buttonPlay.setOnClickListener(view -> playSelectedSound());
        }

        if (buttonPause != null) {
            buttonPause.setOnClickListener(view -> pauseSelectedSound());
        }

        if (buttonStop != null) {
            buttonStop.setOnClickListener(view -> stopSelectedSound());
        }
    }

    private void switchSound(int delta) {
        if (soundResources.isEmpty()) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        currentSoundIndex += delta;

        if (currentSoundIndex < 0) {
            currentSoundIndex = soundResources.size() - 1;
        } else if (currentSoundIndex >= soundResources.size()) {
            currentSoundIndex = 0;
        }

        updateSelectedSoundUi();
    }

    private void updateSelectedSoundUi() {
        if (textViewCurrentSound != null && !soundNames.isEmpty()) {
            textViewCurrentSound.setText(getString(soundNames.get(currentSoundIndex)));
        }
    }

    private void syncCurrentSoundIndex() {
        String selectedSoundKey = sharedPreferences.getString(PREF_SELECTED_SOUND_KEY, "rain");
        if ("forest".equals(selectedSoundKey)) {
            currentSoundIndex = 1;
        } else if ("cafe".equals(selectedSoundKey)) {
            currentSoundIndex = 2;
        } else if ("waves".equals(selectedSoundKey)) {
            currentSoundIndex = 3;
        } else if ("fireplace".equals(selectedSoundKey)) {
            currentSoundIndex = 4;
        } else if ("coffee".equals(selectedSoundKey)) {
            currentSoundIndex = 5;
        } else {
            currentSoundIndex = 0;
        }
    }

    private void playSelectedSound() {
        if (soundResources.isEmpty()) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        releaseMediaPlayer();
        mediaPlayer = MediaPlayer.create(this, soundResources.get(currentSoundIndex));

        if (mediaPlayer == null) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        mediaPlayer.setLooping(true);
        mediaPlayer.start();
    }

    private void pauseSelectedSound() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    private void stopSelectedSound() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
            }
            mediaPlayer.seekTo(0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        requestAudioPermissionIfNeeded();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopNoiseMonitoring();
    }

    private void requestAudioPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            startNoiseMonitoring();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_RECORD_AUDIO_PERMISSION
            );
            textViewNoiseStatus.setText(getString(R.string.microphone_permission_needed));
        }
    }

    private void startNoiseMonitoring() {
        if (mediaRecorder != null) {
            return;
        }

        try {
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.setOutputFile(getCacheDir().getAbsolutePath() + "/aura-monitor.3gp");
            mediaRecorder.prepare();
            isRecorderPrepared = true;
            try {
                mediaRecorder.start();
                noiseHandler.removeCallbacks(noiseRunnable);
                noiseHandler.post(noiseRunnable);
            } catch (RuntimeException runtimeException) {
                textViewNoiseStatus.setText(getString(R.string.microphone_unavailable_message));
                Toast.makeText(this, getString(R.string.microphone_unavailable_message), Toast.LENGTH_SHORT).show();
                stopNoiseMonitoring();
            }
        } catch (Exception exception) {
            textViewNoiseStatus.setText(getString(R.string.microphone_unavailable_message));
            Toast.makeText(this, getString(R.string.microphone_unavailable_message), Toast.LENGTH_SHORT).show();
            stopNoiseMonitoring();
        }
    }

    private void updateNoiseUi() {
        if (mediaRecorder == null) {
            return;
        }

        int amplitude = mediaRecorder.getMaxAmplitude();
        double estimatedDecibel = 20d * Math.log10(Math.max(1, amplitude));
        textViewNoiseValue.setText(
                String.format(Locale.getDefault(), getString(R.string.noise_level_format), estimatedDecibel)
        );

        if (estimatedDecibel > 55d) {
            textViewNoiseStatus.setText(getString(R.string.noise_status_suggestion));
        } else {
            textViewNoiseStatus.setText(getString(R.string.noise_status_stable));
        }

        saveNoiseLog((float) estimatedDecibel);
    }

    private void saveNoiseLog(float estimatedDecibel) {
        if (currentUserId == null || System.currentTimeMillis() - lastSavedNoiseLogAt < 15000L) {
            return;
        }

        String logId = firebaseDatabaseReference.child(NODE_USERS).child(currentUserId).child(NODE_ENVIRONMENT_LOGS).push().getKey();
        if (logId == null) {
            return;
        }

        HashMap<String, Object> values = new HashMap<>();
        values.put("lux", 0f);
        values.put("noiseLevel", estimatedDecibel);
        values.put("locationName", getString(R.string.default_location_name));
        values.put("timestamp", System.currentTimeMillis());

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_ENVIRONMENT_LOGS)
                .child(logId)
                .setValue(values);
        lastSavedNoiseLogAt = System.currentTimeMillis();
    }

    private void stopNoiseMonitoring() {
        noiseHandler.removeCallbacks(noiseRunnable);

        if (mediaRecorder != null) {
            try {
                if (isRecorderPrepared) {
                    mediaRecorder.stop();
                }
            } catch (RuntimeException ignored) {
            }

            mediaRecorder.reset();
            mediaRecorder.release();
            mediaRecorder = null;
            isRecorderPrepared = false;
        }
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopNoiseMonitoring();
        releaseMediaPlayer();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            boolean granted = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;

            if (granted) {
                startNoiseMonitoring();
            } else {
                textViewNoiseStatus.setText(getString(R.string.microphone_permission_denied));
                Toast.makeText(this, getString(R.string.microphone_permission_denied), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
