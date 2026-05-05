package com.example.ecobright.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.ecobright.R;
import com.example.ecobright.models.Task;

import java.util.List;

public class TaskAdapter extends BaseAdapter {

    public interface OnTaskDeleteClickListener {
        void onDeleteClicked(Task task, int position);
    }

    private Context contextReference;
    private List<Task> taskList;
    private LayoutInflater layoutInflaterInstance;
    private final OnTaskDeleteClickListener onTaskDeleteClickListener;

    public TaskAdapter(Context context, List<Task> tasks, OnTaskDeleteClickListener deleteClickListener) {
        this.contextReference = context;
        this.taskList = tasks;
        this.layoutInflaterInstance = LayoutInflater.from(context);
        this.onTaskDeleteClickListener = deleteClickListener;
    }

    @Override
    public int getCount() {
        return taskList.size();
    }

    @Override
    public Object getItem(int position) {
        return taskList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class TaskViewHolder {
        TextView textViewTaskTitle;
        TextView textViewTaskDescription;
        TextView textViewTaskDeadline;
        ImageView imageViewStatus;
        ImageView imageViewEdit;
        ImageView imageViewDelete;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        TaskViewHolder viewHolder;

        if (convertView == null) {
            convertView = layoutInflaterInstance.inflate(R.layout.row_task, parent, false);

            viewHolder = new TaskViewHolder();

            viewHolder.textViewTaskTitle = convertView.findViewById(R.id.tv_task_title);
            viewHolder.textViewTaskDescription = convertView.findViewById(R.id.tv_task_description);
            viewHolder.textViewTaskDeadline = convertView.findViewById(R.id.tv_task_deadline);
            viewHolder.imageViewStatus = convertView.findViewById(R.id.img_task_status);
            viewHolder.imageViewEdit = convertView.findViewById(R.id.img_task_edit);
            viewHolder.imageViewDelete = convertView.findViewById(R.id.img_task_delete);

            convertView.setTag(viewHolder);
        } else {
            viewHolder = (TaskViewHolder) convertView.getTag();
        }

        Task currentTask = taskList.get(position);

        viewHolder.textViewTaskTitle.setText(currentTask.getTitle());
        viewHolder.textViewTaskDescription.setText(
                contextReference.getString(
                        R.string.task_total_duration_format,
                        currentTask.getDurationMinutes()
                )
        );
        viewHolder.textViewTaskDeadline.setText(
                contextReference.getString(
                        R.string.task_progress_format,
                        currentTask.getFocusedMinutes(),
                        currentTask.getRemainingMinutes()
                )
        );

        if (currentTask.isCompleted()) {
            viewHolder.imageViewStatus.setImageResource(R.drawable.check_circle);
        } else {
            viewHolder.imageViewStatus.setImageResource(R.drawable.radio_button_unchecked);
        }

        if (viewHolder.imageViewEdit != null) {
            viewHolder.imageViewEdit.setVisibility(View.GONE);
        }

        if (viewHolder.imageViewDelete != null) {
            viewHolder.imageViewDelete.setOnClickListener(view -> {
                if (onTaskDeleteClickListener != null) {
                    onTaskDeleteClickListener.onDeleteClicked(currentTask, position);
                }
            });
        }

        return convertView;
    }
}
