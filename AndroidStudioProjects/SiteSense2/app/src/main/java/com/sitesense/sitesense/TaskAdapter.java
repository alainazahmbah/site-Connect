package com.sitesense.sitesense;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface TaskActionListener {
        void onTaskChecked(Task task, boolean isChecked);
        void onEditTask(Task task);
        void onDeleteTask(Task task);
    }

    private final List<Task> taskList;
    private final TaskActionListener listener;

    public TaskAdapter(List<Task> taskList, TaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        // Set title
        holder.tvTaskTitle.setText(task.getTitle());

        // Strike through if completed
        if (task.isCompleted()) {
            holder.tvTaskTitle.setPaintFlags(
                    holder.tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTaskTitle.setTextColor(0xFF9E9E9E);
            holder.tvDueDate.setText("Completed");
            holder.tvDueDate.setTextColor(0xFF4CAF50);
        } else {
            holder.tvTaskTitle.setPaintFlags(
                    holder.tvTaskTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTaskTitle.setTextColor(0xFF1A1A1A);

            // Set due date color
            String dueDate = task.getDueDate();
            holder.tvDueDate.setText("Due: " + dueDate);
            if (dueDate != null && dueDate.equalsIgnoreCase("Today")) {
                holder.tvDueDate.setTextColor(0xFFEF5350);
            } else {
                holder.tvDueDate.setTextColor(0xFF9E9E9E);
            }
        }

        // Set priority badge
        if (task.getPriority() != null) {
            holder.tvPriority.setText(task.getPriority());
            holder.tvPriority.setTextColor(task.getPriorityColor());
            holder.tvPriority.setVisibility(View.VISIBLE);
        } else {
            holder.tvPriority.setVisibility(View.GONE);
        }

        // Set assigned to
        if (task.getAssignedTo() != null && !task.getAssignedTo().isEmpty()) {
            holder.tvAssignedTo.setText("@ " + task.getAssignedTo());
            holder.tvAssignedTo.setVisibility(View.VISIBLE);
        } else {
            holder.tvAssignedTo.setVisibility(View.GONE);
        }

        // Checkbox state — prevent triggering listener during bind
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(task.isCompleted());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onTaskChecked(task, isChecked);
        });

        // Edit button
        holder.btnEditTask.setOnClickListener(v -> {
            if (listener != null) listener.onEditTask(task);
        });

        // Delete button
        holder.btnDeleteTask.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteTask(task);
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // ─── UPDATE HELPERS ──────────────────────────────────────────────────────────

    public void updateList(List<Task> newList) {
        taskList.clear();
        taskList.addAll(newList);
        notifyDataSetChanged();
    }

    public void removeTask(Task task) {
        int position = taskList.indexOf(task);
        if (position != -1) {
            taskList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void updateTask(Task updatedTask) {
        for (int i = 0; i < taskList.size(); i++) {
            if (taskList.get(i).getId().equals(updatedTask.getId())) {
                taskList.set(i, updatedTask);
                notifyItemChanged(i);
                break;
            }
        }
    }

    // ─── VIEW HOLDER ─────────────────────────────────────────────────────────────

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView tvTaskTitle;
        TextView tvDueDate;
        TextView tvPriority;
        TextView tvAssignedTo;
        ImageButton btnEditTask;
        ImageButton btnDeleteTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBox);
            tvTaskTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvAssignedTo = itemView.findViewById(R.id.tvAssignedTo);
            btnEditTask = itemView.findViewById(R.id.btnEditTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}