package com.example.ecobright;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecobright.adapters.TaskAdapter;
import com.example.ecobright.models.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TaskManagerActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_TASKS = "tasks";
    private static final String FIELD_TASK_ID = "taskId";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_TITLE = "title";
    private static final String LEGACY_FIELD_DURATION_MINUTES = "duration_minutes";
    private static final String LEGACY_FIELD_FOCUSED_MINUTES = "focused_minutes";
    private static final String LEGACY_FIELD_CREATED_AT = "created_at";
    private static final String FIELD_DESCRIPTION = "description";
    private static final String FIELD_TOTAL_MINUTES = "totalMinutes";
    private static final String FIELD_DURATION_MINUTES = "durationMinutes";
    private static final String FIELD_COMPLETED_MINUTES = "completedMinutes";
    private static final String FIELD_FOCUSED_MINUTES = "focusedMinutes";
    private static final String FIELD_IS_COMPLETED = "isCompleted";
    private static final String FIELD_COMPLETED = "completed";
    private static final String FIELD_CREATED_AT = "createdAt";

    private EditText editTextQuickAddTask;
    private ListView listViewTasks;

    private TaskAdapter taskAdapter;
    private List<Task> taskArrayList;

    private FirebaseAuth firebaseAuthInstance;
    private DatabaseReference firebaseDatabaseReference;

    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_manager);

        initializeFirebase();
        initializeViews();
        initializeTaskList();
        setupClickListeners();
        loadTasksFromFirebaseDatabase();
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
        editTextQuickAddTask = findViewById(R.id.et_quick_add_task);
        listViewTasks = findViewById(R.id.list_tasks);

        View addTaskHeader = findViewById(R.id.task_manager_header);
        ImageView addTaskIcon = findViewById(R.id.img_add_task);

        if (addTaskHeader != null) {
            addTaskHeader.setOnClickListener(view -> openAddTaskScreen());
        }

        if (addTaskIcon != null) {
            addTaskIcon.setOnClickListener(view -> openAddTaskScreen());
        }
    }

    private void initializeTaskList() {
        taskArrayList = new ArrayList<>();
        taskAdapter = new TaskAdapter(this, taskArrayList, this::deleteTaskFromFirebaseDatabase);
        listViewTasks.setAdapter(taskAdapter);
    }

    private void setupClickListeners() {
        editTextQuickAddTask.setOnEditorActionListener((TextView view, int actionId, KeyEvent event) -> {
            boolean isDoneAction = actionId == EditorInfo.IME_ACTION_DONE
                    || actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_SEND;

            boolean isEnterKey = event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;

            if (isDoneAction || isEnterKey) {
                addTaskFromQuickInput();
                return true;
            }

            return false;
        });

        listViewTasks.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < taskArrayList.size()) {
                openFocusSessionScreen(taskArrayList.get(position));
            }
        });

        listViewTasks.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= taskArrayList.size()) {
                return false;
            }

            deleteTaskFromFirebaseDatabase(taskArrayList.get(position), position);
            return true;
        });
    }

    private void loadTasksFromFirebaseDatabase() {
        if (currentUserId == null) {
            return;
        }

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_TASKS)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        taskArrayList.clear();

                        for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                            String taskId = taskSnapshot.child(FIELD_TASK_ID).getValue(String.class);
                            if (TextUtils.isEmpty(taskId)) {
                                taskId = taskSnapshot.getKey();
                            }
                            String title = taskSnapshot.child(FIELD_TITLE).getValue(String.class);
                            if (TextUtils.isEmpty(title)) {
                                title = taskSnapshot.child(FIELD_NAME).getValue(String.class);
                            }
                            String description = taskSnapshot.child(FIELD_DESCRIPTION).getValue(String.class);
                            Integer durationMinutes = taskSnapshot.child(FIELD_DURATION_MINUTES).getValue(Integer.class);
                            if (durationMinutes == null) {
                                durationMinutes = taskSnapshot.child(FIELD_TOTAL_MINUTES).getValue(Integer.class);
                            }
                            if (durationMinutes == null) {
                                durationMinutes = taskSnapshot.child(LEGACY_FIELD_DURATION_MINUTES).getValue(Integer.class);
                            }
                            Integer focusedMinutes = taskSnapshot.child(FIELD_FOCUSED_MINUTES).getValue(Integer.class);
                            if (focusedMinutes == null) {
                                focusedMinutes = taskSnapshot.child(FIELD_COMPLETED_MINUTES).getValue(Integer.class);
                            }
                            if (focusedMinutes == null) {
                                focusedMinutes = taskSnapshot.child(LEGACY_FIELD_FOCUSED_MINUTES).getValue(Integer.class);
                            }
                            Boolean completed = taskSnapshot.child(FIELD_COMPLETED).getValue(Boolean.class);
                            if (completed == null) {
                                completed = taskSnapshot.child(FIELD_IS_COMPLETED).getValue(Boolean.class);
                            }
                            Long createdAt = taskSnapshot.child(FIELD_CREATED_AT).getValue(Long.class);
                            if (createdAt == null) {
                                createdAt = taskSnapshot.child(LEGACY_FIELD_CREATED_AT).getValue(Long.class);
                            }

                            if (taskId == null || TextUtils.isEmpty(title) || durationMinutes == null) {
                                continue;
                            }

                            Task taskObject = new Task(
                                    taskId,
                                    title,
                                    description != null ? description : "",
                                    completed != null && completed,
                                    durationMinutes,
                                    focusedMinutes != null ? focusedMinutes : 0,
                                    createdAt != null ? createdAt : 0L
                            );
                            taskArrayList.add(taskObject);
                        }

                        taskAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(
                                TaskManagerActivity.this,
                                getString(R.string.task_load_failed_message),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    private void addTaskFromQuickInput() {
        String enteredTaskTitle = editTextQuickAddTask.getText().toString().trim();

        if (TextUtils.isEmpty(enteredTaskTitle)) {
            editTextQuickAddTask.setError(getString(R.string.error_task_title_required));
            return;
        }

        openAddTaskScreen(enteredTaskTitle);
    }

    private void deleteTaskFromFirebaseDatabase(Task selectedTask, int position) {
        if (currentUserId == null || selectedTask == null || selectedTask.getTaskId() == null) {
            return;
        }

        Task removedTask = taskArrayList.remove(position);
        taskAdapter.notifyDataSetChanged();

        firebaseDatabaseReference
                .child(NODE_USERS)
                .child(currentUserId)
                .child(NODE_TASKS)
                .child(selectedTask.getTaskId())
                .removeValue()
                .addOnSuccessListener(unused -> Toast.makeText(
                        TaskManagerActivity.this,
                        getString(R.string.task_deleted_message),
                        Toast.LENGTH_SHORT
                ).show())
                .addOnFailureListener(exception -> {
                    taskArrayList.add(position, removedTask);
                    taskAdapter.notifyDataSetChanged();
                    Toast.makeText(
                            TaskManagerActivity.this,
                            getString(R.string.task_delete_failed_message),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    private void openAddTaskScreen() {
        if (editTextQuickAddTask != null) {
            editTextQuickAddTask.setText("");
        }
        startActivity(new Intent(this, AddTaskActivity.class));
    }

    private void openAddTaskScreen(String prefilledTitle) {
        Intent addTaskIntent = new Intent(this, AddTaskActivity.class);
        addTaskIntent.putExtra("prefill_title", prefilledTitle);

        if (editTextQuickAddTask != null) {
            editTextQuickAddTask.setText("");
        }

        startActivity(addTaskIntent);
    }

    private void openFocusSessionScreen(Task selectedTask) {
        if (selectedTask == null || selectedTask.getTaskId() == null) {
            return;
        }

        int sessionMinutes = selectedTask.getRemainingMinutes();
        if (sessionMinutes <= 0) {
            sessionMinutes = selectedTask.getDurationMinutes();
        }

        Intent focusIntent = new Intent(this, FocusSessionActivity.class);
        focusIntent.putExtra("taskId", selectedTask.getTaskId());
        focusIntent.putExtra("taskTitle", selectedTask.getTitle());
        focusIntent.putExtra("durationMinutes", selectedTask.getDurationMinutes());
        focusIntent.putExtra("focusedMinutes", selectedTask.getFocusedMinutes());
        focusIntent.putExtra("remainingMinutes", sessionMinutes);
        startActivity(focusIntent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavHelper.setupBottomNav(this, R.id.nav_tasks_item);
    }
}
