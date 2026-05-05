package com.sitesense.sitesense;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipmentInventoryActivity extends AppCompatActivity
        implements EquipmentAdapter.EquipmentActionListener {

    private FirebaseFirestore db;

    // UI
    private RecyclerView recyclerViewEquipment;
    private LinearLayout emptyStateLayout;
    private TextInputEditText etSearch;
    private TextView tvTotalEquipment, tvAvailableCount;
    private TextView tvInUseCount, tvMaintenanceCount, tvEquipmentCount;
    private MaterialButton btnFilterAll, btnFilterAvailable, btnFilterInUse,
            btnFilterMaintenance, btnFilterDamaged,
            btnFilterTools, btnFilterMachinery;

    // Data
    private EquipmentAdapter adapter;
    private List<Equipment> equipmentList;
    private List<Equipment> allEquipment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equipment_inventory);

        db = FirebaseFirestore.getInstance();

        initViews();
        initRecyclerView();
        loadEquipment();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewEquipment = findViewById(R.id.recyclerViewEquipment);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        etSearch = findViewById(R.id.etSearch);
        tvTotalEquipment = findViewById(R.id.tvTotalEquipment);
        tvAvailableCount = findViewById(R.id.tvAvailableCount);
        tvInUseCount = findViewById(R.id.tvInUseCount);
        tvMaintenanceCount = findViewById(R.id.tvMaintenanceCount);
        tvEquipmentCount = findViewById(R.id.tvEquipmentCount);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterAvailable = findViewById(R.id.btnFilterAvailable);
        btnFilterInUse = findViewById(R.id.btnFilterInUse);
        btnFilterMaintenance = findViewById(R.id.btnFilterMaintenance);
        btnFilterDamaged = findViewById(R.id.btnFilterDamaged);
        btnFilterTools = findViewById(R.id.btnFilterTools);
        btnFilterMachinery = findViewById(R.id.btnFilterMachinery);

        FloatingActionButton fab = findViewById(R.id.fabAddEquipment);
        fab.setOnClickListener(v -> showEquipmentDialog(null));

        // Search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(
                    CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(
                    CharSequence s, int st, int b, int c) {
                adapter.filter(s.toString());
                tvEquipmentCount.setText(
                        adapter.getItemCount() + " items");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Filter buttons
        btnFilterAll.setOnClickListener(v ->
                filterByStatus("All", btnFilterAll));
        btnFilterAvailable.setOnClickListener(v ->
                filterByStatus("Available", btnFilterAvailable));
        btnFilterInUse.setOnClickListener(v ->
                filterByStatus("In Use", btnFilterInUse));
        btnFilterMaintenance.setOnClickListener(v ->
                filterByStatus("Maintenance", btnFilterMaintenance));
        btnFilterDamaged.setOnClickListener(v ->
                filterByStatus("Damaged", btnFilterDamaged));
        btnFilterTools.setOnClickListener(v ->
                filterByStatus("Tools", btnFilterTools));
        btnFilterMachinery.setOnClickListener(v ->
                filterByStatus("Machinery", btnFilterMachinery));
    }

    private void initRecyclerView() {
        equipmentList = new ArrayList<>();
        allEquipment = new ArrayList<>();
        adapter = new EquipmentAdapter(equipmentList, this);
        recyclerViewEquipment.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerViewEquipment.setAdapter(adapter);
        recyclerViewEquipment.setNestedScrollingEnabled(false);
    }

    // ─── LOAD EQUIPMENT (READ) ───────────────────────────────────────────────────

    private void loadEquipment() {
        db.collection("equipment")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " +
                                error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots != null) {
                        allEquipment.clear();
                        for (var doc : snapshots.getDocuments()) {
                            Equipment e = doc.toObject(Equipment.class);
                            if (e != null) {
                                e.setId(doc.getId());
                                allEquipment.add(e);
                            }
                        }
                        adapter.updateList(allEquipment);
                        equipmentList.clear();
                        equipmentList.addAll(allEquipment);
                        updateStats();
                        showEmptyState(allEquipment.isEmpty());
                    }
                });
    }

    // ─── EQUIPMENT DIALOG ─────────────────────────────────────────────────────────

    private void showEquipmentDialog(Equipment existing) {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_add_equipment, null);

        TextInputEditText etName =
                dialogView.findViewById(R.id.etEquipmentName);
        TextInputEditText etQuantity =
                dialogView.findViewById(R.id.etQuantity);
        TextInputEditText etLocation =
                dialogView.findViewById(R.id.etLocation);
        TextInputEditText etAssignedTo =
                dialogView.findViewById(R.id.etAssignedTo);
        TextInputEditText etNotes =
                dialogView.findViewById(R.id.etNotes);
        AutoCompleteTextView spinnerCategory =
                dialogView.findViewById(R.id.spinnerCategory);
        AutoCompleteTextView spinnerStatus =
                dialogView.findViewById(R.id.spinnerStatus);
        AutoCompleteTextView spinnerCondition =
                dialogView.findViewById(R.id.spinnerCondition);

        String[] categories = {"Tools", "Machinery", "Vehicles",
                "Safety", "Materials", "Electrical", "Other"};
        String[] statuses = {"Available", "In Use",
                "Maintenance", "Damaged"};
        String[] conditions = {"Good", "Fair", "Poor"};

        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories));
        spinnerStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, statuses));
        spinnerCondition.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, conditions));

        boolean isEditing = existing != null;
        if (isEditing) {
            etName.setText(existing.getName());
            etQuantity.setText(String.valueOf(existing.getQuantity()));
            etLocation.setText(existing.getLocation());
            etAssignedTo.setText(existing.getAssignedTo());
            etNotes.setText(existing.getNotes());
            spinnerCategory.setText(existing.getCategory(), false);
            spinnerStatus.setText(existing.getStatus(), false);
            spinnerCondition.setText(existing.getCondition(), false);
        } else {
            spinnerCategory.setText("Tools", false);
            spinnerStatus.setText("Available", false);
            spinnerCondition.setText("Good", false);
        }

        new AlertDialog.Builder(this)
                .setTitle(isEditing ? "Edit Equipment" : "Add Equipment")
                .setView(dialogView)
                .setPositiveButton(isEditing ? "Update" : "Add",
                        (d, w) -> {
                            String name = etName.getText() != null ?
                                    etName.getText().toString().trim() : "";
                            String qtyStr = etQuantity.getText() != null ?
                                    etQuantity.getText().toString().trim() : "1";

                            if (name.isEmpty()) {
                                Toast.makeText(this, "Name required",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            int quantity = 1;
                            try {
                                quantity = Integer.parseInt(qtyStr);
                            } catch (NumberFormatException ignored) {}

                            String category = spinnerCategory
                                    .getText().toString();
                            String status = spinnerStatus
                                    .getText().toString();
                            String condition = spinnerCondition
                                    .getText().toString();
                            String location = etLocation.getText() != null ?
                                    etLocation.getText().toString().trim() : "";
                            String assignedTo = etAssignedTo.getText() != null ?
                                    etAssignedTo.getText().toString().trim() : "";
                            String notes = etNotes.getText() != null ?
                                    etNotes.getText().toString().trim() : "";

                            if (isEditing) {
                                updateEquipment(existing.getId(), name,
                                        category, quantity, condition,
                                        status, location, assignedTo, notes);
                            } else {
                                addEquipment(name, category, quantity,
                                        condition, status, location,
                                        assignedTo, notes);
                            }
                        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── CRUD EQUIPMENT ──────────────────────────────────────────────────────────

    private void addEquipment(String name, String category, int quantity,
                              String condition, String status,
                              String location, String assignedTo,
                              String notes) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("category", category);
        data.put("quantity", quantity);
        data.put("condition", condition);
        data.put("status", status);
        data.put("location", location);
        data.put("assignedTo", assignedTo);
        data.put("notes", notes);
        data.put("createdAt", Timestamp.now());

        db.collection("equipment").add(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        name + " added!",
                        Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show());
    }

    private void updateEquipment(String id, String name, String category,
                                 int quantity, String condition,
                                 String status, String location,
                                 String assignedTo, String notes) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("category", category);
        data.put("quantity", quantity);
        data.put("condition", condition);
        data.put("status", status);
        data.put("location", location);
        data.put("assignedTo", assignedTo);
        data.put("notes", notes);

        db.collection("equipment").document(id).update(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onEditEquipment(Equipment equipment) {
        showEquipmentDialog(equipment);
    }

    @Override
    public void onDeleteEquipment(Equipment equipment) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Equipment")
                .setMessage("Delete \"" + equipment.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) ->
                        db.collection("equipment")
                                .document(equipment.getId()).delete()
                                .addOnSuccessListener(r -> {
                                    allEquipment.remove(equipment);
                                    adapter.remove(equipment);
                                    updateStats();
                                    showEmptyState(
                                            allEquipment.isEmpty());
                                    Toast.makeText(this, "Deleted",
                                            Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                        "Failed: " +
                                                                e.getMessage(),
                                                        Toast.LENGTH_SHORT)
                                                .show()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── FILTER ──────────────────────────────────────────────────────────────────

    private void filterByStatus(String filter, MaterialButton selected) {
        int navy = 0xFF112240;
        int white = 0xFFFFFFFF;
        int transparent = 0x00000000;

        for (MaterialButton btn : new MaterialButton[]{
                btnFilterAll, btnFilterAvailable, btnFilterInUse,
                btnFilterMaintenance, btnFilterDamaged,
                btnFilterTools, btnFilterMachinery}) {
            btn.setBackgroundColor(transparent);
            btn.setTextColor(navy);
        }
        selected.setBackgroundColor(navy);
        selected.setTextColor(white);

        adapter.filterByStatus(filter);
        tvEquipmentCount.setText(adapter.getItemCount() + " items");
        showEmptyState(adapter.getItemCount() == 0);
    }

    // ─── UPDATE STATS ─────────────────────────────────────────────────────────────

    private void updateStats() {
        int total = allEquipment.size();
        int available = 0, inUse = 0, maintenance = 0;

        for (Equipment e : allEquipment) {
            if ("Available".equals(e.getStatus())) available++;
            else if ("In Use".equals(e.getStatus())) inUse++;
            else if ("Maintenance".equals(e.getStatus())) maintenance++;
        }

        tvTotalEquipment.setText(String.valueOf(total));
        tvAvailableCount.setText(String.valueOf(available));
        tvInUseCount.setText(String.valueOf(inUse));
        tvMaintenanceCount.setText(String.valueOf(maintenance));
        tvEquipmentCount.setText(total + " item" +
                (total != 1 ? "s" : ""));
    }

    private void showEmptyState(boolean show) {
        emptyStateLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerViewEquipment.setVisibility(
                show ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
