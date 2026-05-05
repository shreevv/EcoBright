package com.example.ecobright.firebase;

import androidx.annotation.NonNull;

import com.example.ecobright.models.Task;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

/*
 * TaskRepository handles CRUD operations for user tasks.
 *
 * Firebase path:
 * users/{userId}/tasks/{taskId}
 */
public class TaskRepository {

    private final DatabaseReference rootDatabaseReference;
    private final String currentUserId;

    public interface TaskListCallback {
        void onSuccess(List<Task> taskList);
        void onFailure();
    }

    public interface TaskOperationCallback {
        void onSuccess();
        void onFailure();
    }

    public TaskRepository() {
        rootDatabaseReference = FirebaseHelper.getFirebaseDatabaseRootReference();
        currentUserId = FirebaseHelper.getCurrentUserId();
    }

    /*
     * Add new task
     */
    public void addNewTask(@NonNull Task taskObject, @NonNull TaskOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        String generatedTaskId = rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .push()
                .getKey();

        if (generatedTaskId == null) {
            callback.onFailure();
            return;
        }

        taskObject.setTaskId(generatedTaskId);

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .child(generatedTaskId)
                .setValue(taskObject)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Load all tasks for current user (realtime)
     */
    public void loadAllTasks(@NonNull TaskListCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        List<Task> taskList = new ArrayList<>();

                        for (DataSnapshot taskSnapshot : snapshot.getChildren()) {
                            Task taskObject = taskSnapshot.getValue(Task.class);

                            if (taskObject != null) {
                                taskList.add(taskObject);
                            }
                        }

                        callback.onSuccess(taskList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onFailure();
                    }
                });
    }

    /*
     * Update task completion status
     */
    public void updateTaskCompletionStatus(@NonNull String taskId,
                                           boolean completionStatus,
                                           @NonNull TaskOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .child(taskId)
                .child(FirebaseHelper.FIELD_COMPLETED)
                .setValue(completionStatus)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }

    /*
     * Delete a task
     */
    public void deleteTaskById(@NonNull String taskId,
                               @NonNull TaskOperationCallback callback) {

        if (currentUserId == null) {
            callback.onFailure();
            return;
        }

        rootDatabaseReference
                .child(FirebaseHelper.NODE_USERS)
                .child(currentUserId)
                .child(FirebaseHelper.NODE_TASKS)
                .child(taskId)
                .removeValue()
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure());
    }
}
