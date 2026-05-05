package com.example.ecobright;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class AddTaskActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_TASKS = "tasks";
    private static final String FIELD_TASK_ID = "taskId";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_TITLE = "title";
    private static final String FIELD_DESCRIPTION = "description";
    private static final String FIELD_TOTAL_MINUTES = "totalMinutes";
    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_COMPLETED_MINUTES = "completedMinutes";
    private static final String FIELD_FOCUSED_MINUTES = "focusedMinutes";
    private static final String FIELD_IS_COMPLETED = "isCompleted";
    private static final String FIELD_COMPLETED = "completed";
    private static final String FIELD_CREATED_AT = "createdAt";

    private EditText editTextTaskTitle;
    private EditText editTextTaskDuration;
    private RadioButton radioDurationHours;

    private FirebaseAuth firebaseAuthInstance;
    private DatabaseReference firebaseDatabaseReference;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        initializeFirebase();
        initializeViews();
        setupSaveButtonClickListener();
    }

    private void initializeFirebase() {
        firebaseAuthInstance = FirebaseAuth.getInstance();
        firebaseDatabaseReference = FirebaseDatabase.getInstance().getReference();

        FirebaseUser currentFirebaseUser = firebaseAuthInstance.getCurrentUser();

        if (currentFirebaseUser != null) {
            currentUserId = currentFirebaseUser.getUid();
        }
    }

    private void initializeViews() {
        editTextTaskTitle = findViewById(R.id.et_task_title);
        editTextTaskDuration = findViewById(R.id.et_task_duration);
        radioDurationHours = findViewById(R.id.rb_duration_hours);

        String prefilledTitle = getIntent().getStringExtra("prefill_title");
        if (!TextUtils.isEmpty(prefilledTitle) && editTextTaskTitle != null) {
            editTextTaskTitle.setText(prefilledTitle);
            editTextTaskTitle.setSelection(prefilledTitle.length());
        }
    }

    private void setupSaveButtonClickListener() {
        Button saveButton = findViewById(R.id.btn_save_task);
        View saveIcon = findViewById(R.id.img_add_task_save);

        if (saveButton != null) {
            saveButton.setOnClickListener(view -> validateAndSaveTaskToDatabase());
        }

        if (saveIcon != null) {
            saveIcon.setOnClickListener(view -> validateAndSaveTaskToDatabase());
        }
    }

    private void validateAndSaveTaskToDatabase() {
        String enteredTaskTitle = editTextTaskTitle.getText().toString().trim();
        String enteredTaskDuration = editTextTaskDuration.getText().toString().trim();

        if (TextUtils.isEmpty(enteredTaskTitle)) {
            editTextTaskTitle.setError(getString(R.string.error_task_title_required));
            return;
        }

        if (TextUtils.isEmpty(enteredTaskDuration)) {
            editTextTaskDuration.setError(getString(R.string.error_task_duration_required));
            return;
        }

        int durationValue;

        try {
            durationValue = Integer.parseInt(enteredTaskDuration);
        } catch (NumberFormatException exception) {
            editTextTaskDuration.setError(getString(R.string.error_task_duration_invalid));
            return;
        }

        if (durationValue <= 0) {
            editTextTaskDuration.setError(getString(R.string.error_task_duration_invalid));
            return;
        }

        int durationInMinutes = radioDurationHours != null && radioDurationHours.isChecked()
                ? durationValue * 60
                : durationValue;

        if (durationInMinutes < 5 || durationInMinutes > 180) {
            editTextTaskDuration.setError(getString(R.string.error_task_duration_range));
            return;
        }

        if (currentUserId == null) {
            Toast.makeText(this, getString(R.string.login_required_message), Toast.LENGTH_SHORT).show();
            return;
        }

        String generatedTaskId = firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_TASKS)
                .push()
                .getKey();

        if (generatedTaskId == null) {
            Toast.makeText(this, getString(R.string.task_save_failed_message), Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> taskDataMap = new HashMap<>();
        taskDataMap.put(FIELD_TASK_ID, generatedTaskId);
        taskDataMap.put(FIELD_NAME, enteredTaskTitle);
        taskDataMap.put(FIELD_TITLE, enteredTaskTitle);
        taskDataMap.put(FIELD_DESCRIPTION, "");
        taskDataMap.put(FIELD_TOTAL_MINUTES, durationInMinutes);
        taskDataMap.put(FIELD_DURATION_MINUTES, durationInMinutes);
        taskDataMap.put(FIELD_COMPLETED_MINUTES, 0);
        taskDataMap.put(FIELD_FOCUSED_MINUTES, 0);
        taskDataMap.put(FIELD_IS_COMPLETED, false);
        taskDataMap.put(FIELD_COMPLETED, false);
        taskDataMap.put(FIELD_CREATED_AT, System.currentTimeMillis());

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_TASKS)
                .child(generatedTaskId)
                .setValue(taskDataMap)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(
                            AddTaskActivity.this,
                            getString(R.string.task_saved_success),
                            Toast.LENGTH_SHORT
                    ).show();
                    finish();
                })
                .addOnFailureListener(exception -> Toast.makeText(
                        AddTaskActivity.this,
                        getString(R.string.task_save_failed_message),
                        Toast.LENGTH_SHORT
                ).show());
    }
}
