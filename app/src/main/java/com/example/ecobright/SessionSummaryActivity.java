package com.example.ecobright;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SessionSummaryActivity extends AppCompatActivity {

    private static final String EXTRA_SCORE = "score";
    private static final String EXTRA_DURATION = "duration";
    private static final String EXTRA_NOISE = "noise";
    private static final String EXTRA_LUX = "lux";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_summary);

        displaySessionSummary();

        View backButton = findViewById(R.id.btn_back_to_dashboard);
        if (backButton != null) {
            backButton.setOnClickListener(view -> {
                startActivity(new Intent(SessionSummaryActivity.this, MainActivity.class));
                finish();
            });
        }
    }

    private void displaySessionSummary() {
        Intent intent = getIntent();
        int score = intent != null ? intent.getIntExtra(EXTRA_SCORE, 78) : 78;
        int duration = intent != null ? intent.getIntExtra(EXTRA_DURATION, 0) : 0;
        float noise = intent != null ? intent.getFloatExtra(EXTRA_NOISE, 0f) : 0f;
        float lux = intent != null ? intent.getFloatExtra(EXTRA_LUX, 0f) : 0f;

        TextView durationText = findViewById(R.id.tv_summary_duration);
        TextView scoreText = findViewById(R.id.tv_summary_score);
        TextView noiseText = findViewById(R.id.tv_summary_noise);
        TextView lightText = findViewById(R.id.tv_summary_light);

        if (durationText != null) {
            durationText.setText(getString(R.string.session_duration_format, Math.max(duration, 0)));
        }
        if (scoreText != null) {
            scoreText.setText(getString(R.string.summary_focus_score_format, Math.max(0, Math.min(100, score))));
        }
        if (noiseText != null) {
            noiseText.setText(getNoiseLabel(noise));
        }
        if (lightText != null) {
            lightText.setText(getLightLabel(lux));
        }
    }

    private String getNoiseLabel(float noise) {
        if (noise <= 0f || noise < 50f) {
            return getString(R.string.summary_noise_quiet);
        }
        if (noise <= StudyZoneHelper.DEFAULT_NOISE_THRESHOLD) {
            return getString(R.string.summary_noise_moderate);
        }
        return getString(R.string.summary_noise_noisy);
    }

    private String getLightLabel(float lux) {
        if (lux > 0f && lux < StudyZoneHelper.DEFAULT_LIGHT_LOW_THRESHOLD) {
            return getString(R.string.summary_light_dim);
        }
        if (lux > StudyZoneHelper.DEFAULT_LIGHT_HIGH_THRESHOLD) {
            return getString(R.string.summary_light_bright);
        }
        return getString(R.string.summary_light_good);
    }
}
