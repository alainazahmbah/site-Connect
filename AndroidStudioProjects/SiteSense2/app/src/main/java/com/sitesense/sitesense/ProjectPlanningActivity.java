package com.sitesense.sitesense;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectPlanningActivity extends AppCompatActivity
        implements TaskAdapter.TaskActionListener {

    // Firebase
    private FirebaseFirestore db;

    // UI
    private RecyclerView recyclerViewTasks;
    private ProgressBar progressBar;
    private TextView tvProgressText;
    private TextView tvTotalTasks, tvCompletedTasks, tvPendingTasks;
    private TextView tvMilestoneTitle, tvMilestoneDescription;
    private Chip chipPriority, chipAssigned;
    private LinearLayout emptyStateLayout;
    private MaterialButton btnFilterAll, btnFilterPending, btnFilterDone;

    // Adapter
    private TaskAdapter taskAdapter;
    private List<Task> taskList;
    private List<Task> allTasks;

    // Current milestone
    private Milestone currentMilestone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_planning);

        db = FirebaseFirestore.getInstance();

        initViews();
        initRecyclerView();
        loadTasks();
        loadLatestMilestone();
    }

    // ─── INIT VIEWS ──────────────────────────────────────────────────────────────

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        progressBar = findViewById(R.id.progressBar);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks);
        tvPendingTasks = findViewById(R.id.tvPendingTasks);
        tvMilestoneTitle = findViewById(R.id.tvMilestoneTitle);
        tvMilestoneDescription = findViewById(R.id.tvMilestoneDescription);
        chipPriority = findViewById(R.id.chipPriority);
        chipAssigned = findViewById(R.id.chipAssigned);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterPending = findViewById(R.id.btnFilterPending);
        btnFilterDone = findViewById(R.id.btnFilterDone);

        // FAB
        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v -> showTaskDialog(null));

        // Add Milestone button
        findViewById(R.id.btnAddMilestone).setOnClickListener(v -> showMilestoneDialog());

        // Milestone card click to edit
        findViewById(R.id.milestoneCard).setOnClickListener(v -> {
            if (currentMilestone != null) showEditMilestoneDialog(currentMilestone);
        });

        // Filter buttons
        btnFilterAll.setOnClickListener(v -> filterTasks("All", btnFilterAll));
        btnFilterPending.setOnClickListener(v -> filterTasks("Pending", btnFilterPending));
        btnFilterDone.setOnClickListener(v -> filterTasks("Done", btnFilterDone));
    }

    private void initRecyclerView() {
        taskList = new ArrayList<>();
        allTasks = new ArrayList<>();
        taskAdapter = new TaskAdapter(taskList, this);
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(taskAdapter);
        recyclerViewTasks.setNestedScrollingEnabled(false);
    }

    // ─── LOAD TASKS (READ) ───────────────────────────────────────────────────────

    private void loadTasks() {
        db.collection("tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading tasks: "
                                + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshots != null) {
                        allTasks.clear();
                        for (var doc : snapshots.getDocuments()) {
                            Task task = doc.toObject(Task.class);
                            if (task != null) {
                                task.setId(doc.getId());
                                allTasks.add(task);
                            }
                        }
                        taskAdapter.updateList(allTasks);
                        taskList.clear();
                        taskList.addAll(allTasks);
                        updateProgress();
                        showEmptyState(allTasks.isEmpty());
                    }
                });
    }

    // ─── LOAD MILESTONE (READ) ───────────────────────────────────────────────────

    private void loadLatestMilestone() {
        db.collection("milestones")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) return;

                    if (snapshots != null && !snapshots.isEmpty()) {
                        Milestone milestone = snapshots.getDocuments()
                                .get(0).toObject(Milestone.class);
                        if (milestone != null) {
                            milestone.setId(snapshots.getDocuments().get(0).getId());
                            currentMilestone = milestone;
                            updateMilestoneUI(milestone);
                        }
                    }
                });
    }

    private void updateMilestoneUI(Milestone milestone) {
        String title = milestone.getTitle() + " — " + milestone.getDate();
        tvMilestoneTitle.setText(title);
        tvMilestoneDescription.setText(milestone.getDescription());
        chipPriority.setText(milestone.getPriority());
        chipAssigned.setText(milestone.getAssignedTo());
    }

    // ─── ADD/EDIT TASK DIALOG (CREATE + UPDATE) ──────────────────────────────────

    private void showTaskDialog(Task existingTask) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_task, null);

        TextInputEditText etTitle = dialogView.findViewById(R.id.etTaskTitle);
        TextInputEditText etDueDate = dialogView.findViewById(R.id.etDueDate);
        TextInputEditText etAssignedTo = dialogView.findViewById(R.id.etAssignedTo);
        AutoCompleteTextView spinnerPriority = dialogView.findViewById(R.id.spinnerPriority);
        CheckBox checkBoxCompleted = dialogView.findViewById(R.id.checkBoxCompleted);

        // Priority dropdown
        String[] priorities = {"High", "Medium", "Low"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, priorities);
        spinnerPriority.setAdapter(adapter);

        // Pre fill if editing
        boolean isEditing = existingTask != null;
        if (isEditing) {
            etTitle.setText(existingTask.getTitle());
            etDueDate.setText(existingTask.getDueDate());
            etAssignedTo.setText(existingTask.getAssignedTo());
            spinnerPriority.setText(existingTask.getPriority(), false);
            checkBoxCompleted.setChecked(existingTask.isCompleted());
        } else {
            spinnerPriority.setText("Medium", false);
        }

        new AlertDialog.Builder(this)
                .setTitle(isEditing ? "Edit Task" : "Add New Task")
                .setView(dialogView)
                .setPositiveButton(isEditing ? "Update" : "Add", (dialog, which) -> {
                    String title = etTitle.getText() != null ?
                            etTitle.getText().toString().trim() : "";
                    String dueDate = etDueDate.getText() != null ?
                            etDueDate.getText().toString().trim() : "";
                    String assignedTo = etAssignedTo.getText() != null ?
                            etAssignedTo.getText().toString().trim() : "";
                    String priorityValue = spinnerPriority.getText().toString();
                    boolean completed = checkBoxCompleted.isChecked();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Please enter a task title",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isEditing) {
                        updateTask(existingTask.getId(), title, dueDate,
                                assignedTo, priorityValue, completed);
                    } else {
                        addTask(title, dueDate, assignedTo, priorityValue, completed);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── ADD TASK (CREATE) ───────────────────────────────────────────────────────

    private void addTask(String title, String dueDate, String assignedTo,
                         String priority, boolean completed) {
        Map<String, Object> taskData = new HashMap<>();
        taskData.put("title", title);
        taskData.put("dueDate", dueDate);
        taskData.put("assignedTo", assignedTo);
        taskData.put("priority", priority);
        taskData.put("completed", completed);
        taskData.put("createdAt", Timestamp.now());

        db.collection("tasks")
                .add(taskData)
                .addOnSuccessListener(ref ->
                        Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    // ─── UPDATE TASK (UPDATE) ────────────────────────────────────────────────────

    private void updateTask(String taskId, String title, String dueDate,
                            String assignedTo, String priority, boolean completed) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("title", title);
        updates.put("dueDate", dueDate);
        updates.put("assignedTo", assignedTo);
        updates.put("priority", priority);
        updates.put("completed", completed);

        db.collection("tasks")
                .document(taskId)
                .update(updates)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    // ─── TASK CHECKED (UPDATE) ───────────────────────────────────────────────────

    @Override
    public void onTaskChecked(Task task, boolean isChecked) {
        db.collection("tasks")
                .document(task.getId())
                .update("completed", isChecked)
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to update task",
                                Toast.LENGTH_SHORT).show());
    }

    // ─── EDIT TASK ───────────────────────────────────────────────────────────────

    @Override
    public void onEditTask(Task task) {
        showTaskDialog(task);
    }

    // ─── DELETE TASK (DELETE) ────────────────────────────────────────────────────

    @Override
    public void onDeleteTask(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("tasks")
                            .document(task.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {
                                taskAdapter.removeTask(task);
                                allTasks.remove(task);
                                updateProgress();
                                showEmptyState(allTasks.isEmpty());
                                Toast.makeText(this, "Task deleted",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── ADD MILESTONE DIALOG (CREATE) ───────────────────────────────────────────

    private void showMilestoneDialog() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_add_milestone, null);

        TextInputEditText etTitle = dialogView.findViewById(R.id.etMilestoneTitle);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etMilestoneDescription);
        TextInputEditText etDate = dialogView.findViewById(R.id.etMilestoneDate);
        TextInputEditText etAssignedTo = dialogView.findViewById(R.id.etMilestoneAssignedTo);
        AutoCompleteTextView spinnerPriority = dialogView.findViewById(R.id.spinnerMilestonePriority);

        String[] priorities = {"High Priority", "Medium Priority", "Low Priority"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, priorities);
        spinnerPriority.setAdapter(adapter);
        spinnerPriority.setText(priorities[0], false);

        new AlertDialog.Builder(this)
                .setTitle("Add Milestone")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String title = etTitle.getText() != null ?
                            etTitle.getText().toString().trim() : "";
                    String description = etDescription.getText() != null ?
                            etDescription.getText().toString().trim() : "";
                    String date = etDate.getText() != null ?
                            etDate.getText().toString().trim() : "";
                    String assignedTo = etAssignedTo.getText() != null ?
                            etAssignedTo.getText().toString().trim() : "";
                    String priorityValue = spinnerPriority.getText().toString();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Please enter a milestone title",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    saveMilestone(null, title, description, date, assignedTo, priorityValue);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── EDIT MILESTONE DIALOG (UPDATE) ──────────────────────────────────────────

    private void showEditMilestoneDialog(Milestone milestone) {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_add_milestone, null);

        TextInputEditText etTitle = dialogView.findViewById(R.id.etMilestoneTitle);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etMilestoneDescription);
        TextInputEditText etDate = dialogView.findViewById(R.id.etMilestoneDate);
        TextInputEditText etAssignedTo = dialogView.findViewById(R.id.etMilestoneAssignedTo);
        AutoCompleteTextView spinnerPriority = dialogView.findViewById(R.id.spinnerMilestonePriority);

        String[] priorities = {"High Priority", "Medium Priority", "Low Priority"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, priorities);
        spinnerPriority.setAdapter(adapter);

        // Pre fill
        etTitle.setText(milestone.getTitle());
        etDescription.setText(milestone.getDescription());
        etDate.setText(milestone.getDate());
        etAssignedTo.setText(milestone.getAssignedTo());
        spinnerPriority.setText(milestone.getPriority(), false);

        new AlertDialog.Builder(this)
                .setTitle("Edit Milestone")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    String title = etTitle.getText() != null ?
                            etTitle.getText().toString().trim() : "";
                    String description = etDescription.getText() != null ?
                            etDescription.getText().toString().trim() : "";
                    String date = etDate.getText() != null ?
                            etDate.getText().toString().trim() : "";
                    String assignedTo = etAssignedTo.getText() != null ?
                            etAssignedTo.getText().toString().trim() : "";
                    String priorityValue = spinnerPriority.getText().toString();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Please enter a milestone title",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    saveMilestone(milestone.getId(), title, description,
                            date, assignedTo, priorityValue);
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("Delete", (dialog, which) -> deleteMilestone(milestone))
                .show();
    }

    // ─── SAVE MILESTONE (CREATE + UPDATE) ────────────────────────────────────────

    private void saveMilestone(String existingId, String title, String description,
                               String date, String assignedTo, String priority) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("description", description);
        data.put("date", date);
        data.put("assignedTo", assignedTo);
        data.put("priority", priority);
        data.put("completed", false);
        data.put("createdAt", Timestamp.now());

        if (existingId != null) {
            // Update
            db.collection("milestones")
                    .document(existingId)
                    .update(data)
                    .addOnSuccessListener(unused ->
                            Toast.makeText(this, "Milestone updated!",
                                    Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show());
        } else {
            // Create
            db.collection("milestones")
                    .add(data)
                    .addOnSuccessListener(ref ->
                            Toast.makeText(this, "Milestone added!",
                                    Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show());
        }
    }

    // ─── DELETE MILESTONE (DELETE) ───────────────────────────────────────────────

    private void deleteMilestone(Milestone milestone) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Milestone")
                .setMessage("Delete \"" + milestone.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("milestones")
                            .document(milestone.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {
                                currentMilestone = null;
                                tvMilestoneTitle.setText("No milestones yet");
                                tvMilestoneDescription.setText(
                                        "Tap + Add to create a milestone");
                                chipPriority.setText("Priority");
                                chipAssigned.setText("Assigned");
                                Toast.makeText(this, "Milestone deleted",
                                        Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Failed: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── FILTER TASKS ────────────────────────────────────────────────────────────

    private void filterTasks(String filter, MaterialButton selectedBtn) {
        // Reset button styles
        for (MaterialButton btn : new MaterialButton[]{
                btnFilterAll, btnFilterPending, btnFilterDone}) {
            btn.setStrokeColorResource(R.color.primary);
            btn.setTextColor(getResources().getColor(R.color.primary, null));
        }
        selectedBtn.setBackgroundColor(getResources().getColor(R.color.primary, null));
        selectedBtn.setTextColor(getResources().getColor(android.R.color.white, null));

        List<Task> filtered = new ArrayList<>();
        for (Task task : allTasks) {
            if (filter.equals("All") ||
                    (filter.equals("Pending") && !task.isCompleted()) ||
                    (filter.equals("Done") && task.isCompleted())) {
                filtered.add(task);
            }
        }
        taskList.clear();
        taskList.addAll(filtered);
        taskAdapter.notifyDataSetChanged();
        showEmptyState(filtered.isEmpty());
    }

    // ─── UPDATE PROGRESS ─────────────────────────────────────────────────────────

    private void updateProgress() {
        int total = allTasks.size();
        int completed = 0;
        for (Task task : allTasks) {
            if (task.isCompleted()) completed++;
        }
        int pending = total - completed;
        int progress = total > 0 ? (completed * 100) / total : 0;

        progressBar.setProgress(progress);
        String progressTxt = "Overall Progress: " + progress + "%";
        tvProgressText.setText(progressTxt);
        tvTotalTasks.setText("Total: " + total);
        tvCompletedTasks.setText("Done: " + completed);
        tvPendingTasks.setText("Pending: " + pending);
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────

    private void showEmptyState(boolean show) {
        emptyStateLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerViewTasks.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}