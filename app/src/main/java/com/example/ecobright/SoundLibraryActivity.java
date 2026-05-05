package com.example.ecobright;

import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ecobright.adapters.SoundAdapter;
import com.example.ecobright.models.SoundItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SoundLibraryActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_SETTINGS = "settings";
    private static final String FIELD_SELECTED_SOUND_KEY = "selectedSoundKey";
    private static final String FIELD_SELECTED_SOUND_NAME = "selectedSoundName";
    private static final String PREFS_FOCUS = "eco_bright_focus_prefs";
    private static final String PREF_SELECTED_SOUND_KEY = "selected_sound_key";
    private static final String PREF_SELECTED_SOUND_NAME = "selected_sound_name";

    private ListView listViewSounds;
    private SoundAdapter soundAdapter;
    private final List<SoundItem> soundItemList = new ArrayList<>();
    private MediaPlayer mediaPlayerInstance;
    private ImageButton buttonPlay;
    private ImageButton buttonPause;
    private TextView textViewCurrentSoundName;
    private TextView textViewCurrentSoundLabel;

    private FirebaseAuth firebaseAuthInstance;
    private DatabaseReference firebaseDatabaseReference;
    private String currentUserId;
    private SharedPreferences sharedPreferences;
    private SoundItem selectedSoundItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sound_library);

        initializeFirebase();
        initializePreferences();
        initializeViews();
        prepareSoundListData();
        restoreSelectedSound();
        setupListView();
        setupSoundControlButtons();
    }

    private void initializeFirebase() {
        firebaseAuthInstance = FirebaseAuth.getInstance();
        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentFirebaseUser = firebaseAuthInstance.getCurrentUser();
        if (currentFirebaseUser != null) {
            currentUserId = currentFirebaseUser.getUid();
        }
    }

    private void initializePreferences() {
        sharedPreferences = getSharedPreferences(PREFS_FOCUS, MODE_PRIVATE);
    }

    private void initializeViews() {
        listViewSounds = findViewById(R.id.list_sounds);
        buttonPlay = findViewById(R.id.btn_current_sound_play);
        buttonPause = findViewById(R.id.btn_current_sound_pause);
        textViewCurrentSoundName = findViewById(R.id.tv_current_sound_name);
        textViewCurrentSoundLabel = findViewById(R.id.tv_current_sound_label);
    }

    private void prepareSoundListData() {
        addSoundItemIfAvailable("rain", "ambient_rain", R.string.sound_rain, R.drawable.waves, R.string.category_water);
        addSoundItemIfAvailable("forest", "ambient_forest", R.string.sound_forest, R.drawable.forest, R.string.category_nature);
        addSoundItemIfAvailable("cafe", "ambient_cafe", R.string.sound_cafe, R.drawable.local_cafe, R.string.category_cafe);
        addSoundItemIfAvailable("waves", "ambient_ocean", R.string.sound_ocean, R.drawable.water_drop, R.string.category_water);
        addSoundItemIfAvailable("fireplace", "ambient_bonfire", R.string.sound_bonfire, R.drawable.fireplace, R.string.category_fire);
        addSoundItemIfAvailable("coffee", "ambient_pure_white", R.string.sound_white_noise, R.drawable.coffee, R.string.category_cafe);
    }

    private void addSoundItemIfAvailable(String soundKey,
                                         String rawName,
                                         int nameResId,
                                         int iconResId,
                                         int categoryResId) {
        int soundResId = getResources().getIdentifier(rawName, "raw", getPackageName());
        if (soundResId == 0) {
            return;
        }

        soundItemList.add(new SoundItem(
                soundKey,
                getString(nameResId),
                soundResId,
                iconResId,
                categoryResId
        ));
    }

    private void restoreSelectedSound() {
        String savedSoundKey = sharedPreferences.getString(PREF_SELECTED_SOUND_KEY, null);
        selectedSoundItem = findSoundByKey(savedSoundKey);

        if (selectedSoundItem == null && !soundItemList.isEmpty()) {
            selectedSoundItem = soundItemList.get(0);
        }

        updateCurrentSoundUi();
        syncSelectedSoundFromFirebase();
    }

    private void syncSelectedSoundFromFirebase() {
        if (currentUserId == null) {
            return;
        }

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .child(FIELD_SELECTED_SOUND_KEY)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String firebaseSoundKey = snapshot.getValue(String.class);
                        SoundItem firebaseSound = findSoundByKey(firebaseSoundKey);

                        if (firebaseSound != null) {
                            selectedSoundItem = firebaseSound;
                            saveSelectedSoundLocally(firebaseSound.getSoundKey(), firebaseSound.getSoundName());
                            updateCurrentSoundUi();
                            if (soundAdapter != null) {
                                soundAdapter.setSelectedSoundKey(firebaseSound.getSoundKey());
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(
                                SoundLibraryActivity.this,
                                error.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    private void setupListView() {
        soundAdapter = new SoundAdapter(this, soundItemList, new SoundAdapter.SoundActionListener() {
            @Override
            public void onPreviewSound(SoundItem soundItem) {
                previewSound(soundItem);
            }

            @Override
            public void onStopPreview() {
                stopPreviewSound();
            }
        });
        if (selectedSoundItem != null) {
            soundAdapter.setSelectedSoundKey(selectedSoundItem.getSoundKey());
        }
        listViewSounds.setAdapter(soundAdapter);

        listViewSounds.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= soundItemList.size()) {
                return;
            }

            selectedSoundItem = soundItemList.get(position);
            saveSelectedSound(selectedSoundItem);
            updateCurrentSoundUi();
            soundAdapter.setSelectedSoundKey(selectedSoundItem.getSoundKey());
            Toast.makeText(
                    SoundLibraryActivity.this,
                    getString(R.string.sound_selected_message),
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    private void setupSoundControlButtons() {
        buttonPlay.setOnClickListener(view -> previewSound(selectedSoundItem));
        buttonPause.setOnClickListener(view -> stopPreviewSound());
    }

    private void previewSound(SoundItem soundItem) {
        if (soundItem == null || soundItem.getSoundResourceId() == 0) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        releaseMediaPlayer();
        mediaPlayerInstance = MediaPlayer.create(this, soundItem.getSoundResourceId());

        if (mediaPlayerInstance == null) {
            Toast.makeText(this, getString(R.string.sound_missing_message), Toast.LENGTH_SHORT).show();
            return;
        }

        mediaPlayerInstance.start();
        Toast.makeText(this, getString(R.string.sound_playing), Toast.LENGTH_SHORT).show();
    }

    private void stopPreviewSound() {
        if (mediaPlayerInstance == null) {
            return;
        }

        if (mediaPlayerInstance.isPlaying()) {
            mediaPlayerInstance.pause();
        }
        mediaPlayerInstance.seekTo(0);
        Toast.makeText(this, getString(R.string.sound_preview_stopped), Toast.LENGTH_SHORT).show();
    }

    private void saveSelectedSound(SoundItem soundItem) {
        if (soundItem == null || TextUtils.isEmpty(soundItem.getSoundKey())) {
            return;
        }

        saveSelectedSoundLocally(soundItem.getSoundKey(), soundItem.getSoundName());

        if (currentUserId == null) {
            return;
        }

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .child(FIELD_SELECTED_SOUND_KEY)
                .setValue(soundItem.getSoundKey());

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_SETTINGS)
                .child(FIELD_SELECTED_SOUND_NAME)
                .setValue(soundItem.getSoundName());
    }

    private void saveSelectedSoundLocally(String soundKey, String soundName) {
        sharedPreferences.edit()
                .putString(PREF_SELECTED_SOUND_KEY, soundKey)
                .putString(PREF_SELECTED_SOUND_NAME, soundName)
                .apply();
    }

    private void updateCurrentSoundUi() {
        if (textViewCurrentSoundName == null) {
            return;
        }

        if (selectedSoundItem == null) {
            textViewCurrentSoundName.setText(getString(R.string.main_sound_none));
            if (textViewCurrentSoundLabel != null) {
                textViewCurrentSoundLabel.setText(getString(R.string.current_sound));
            }
            return;
        }

        textViewCurrentSoundName.setText(selectedSoundItem.getSoundName());
        if (textViewCurrentSoundLabel != null) {
            textViewCurrentSoundLabel.setText(getString(R.string.current_sound));
        }
    }

    private SoundItem findSoundByKey(String soundKey) {
        if (TextUtils.isEmpty(soundKey)) {
            return null;
        }

        for (SoundItem soundItem : soundItemList) {
            if (soundKey.equals(soundItem.getSoundKey())) {
                return soundItem;
            }
        }

        return null;
    }

    private void releaseMediaPlayer() {
        if (mediaPlayerInstance != null) {
            mediaPlayerInstance.release();
            mediaPlayerInstance = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, View.NO_ID);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseMediaPlayer();
    }
}
