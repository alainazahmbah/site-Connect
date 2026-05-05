package com.sitesense.sitesense;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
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
import java.util.Locale;
import java.util.Map;

public class FinanceActivity extends AppCompatActivity
        implements TransactionAdapter.TransactionActionListener {

    private FirebaseFirestore db;

    // UI
    private RecyclerView recyclerViewTransactions;
    private LinearLayout emptyStateLayout;
    private TextView tvTotalBalance, tvTotalIncome, tvTotalExpenses;
    private TextView tvBudgetLabel, tvBudgetRemaining;
    private TextView tvBudgetSpent, tvBudgetTotal, tvTransactionCount;
    private ProgressBar budgetProgressBar;
    private MaterialButton btnFilterAll, btnFilterIncome, btnFilterExpense,
            btnFilterFood, btnFilterTransport, btnFilterMaterials;

    // Data
    private TransactionAdapter adapter;
    private List<Transaction> transactionList;
    private List<Transaction> allTransactions;
    private double totalBudget = 0;

    // Transaction type selection
    private boolean isExpense = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finance);

        db = FirebaseFirestore.getInstance();

        initViews();
        initRecyclerView();
        loadTransactions();
        loadBudget();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewTransactions = findViewById(R.id.recyclerViewTransactions);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        tvTotalBalance = findViewById(R.id.tvTotalBalance);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvBudgetLabel = findViewById(R.id.tvBudgetLabel);
        tvBudgetRemaining = findViewById(R.id.tvBudgetRemaining);
        tvBudgetSpent = findViewById(R.id.tvBudgetSpent);
        tvBudgetTotal = findViewById(R.id.tvBudgetTotal);
        tvTransactionCount = findViewById(R.id.tvTransactionCount);
        budgetProgressBar = findViewById(R.id.budgetProgressBar);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterIncome = findViewById(R.id.btnFilterIncome);
        btnFilterExpense = findViewById(R.id.btnFilterExpense);
        btnFilterFood = findViewById(R.id.btnFilterFood);
        btnFilterTransport = findViewById(R.id.btnFilterTransport);
        btnFilterMaterials = findViewById(R.id.btnFilterMaterials);

        FloatingActionButton fab = findViewById(R.id.fabAddTransaction);
        fab.setOnClickListener(v -> showTransactionDialog(null));

        findViewById(R.id.btnSetBudget).setOnClickListener(v -> showBudgetDialog());

        btnFilterAll.setOnClickListener(v -> filterTransactions("All", btnFilterAll));
        btnFilterIncome.setOnClickListener(v ->
                filterTransactions("income", btnFilterIncome));
        btnFilterExpense.setOnClickListener(v ->
                filterTransactions("expense", btnFilterExpense));
        btnFilterFood.setOnClickListener(v ->
                filterTransactions("Food", btnFilterFood));
        btnFilterTransport.setOnClickListener(v ->
                filterTransactions("Transport", btnFilterTransport));
        btnFilterMaterials.setOnClickListener(v ->
                filterTransactions("Materials", btnFilterMaterials));
    }

    private void initRecyclerView() {
        transactionList = new ArrayList<>();
        allTransactions = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList, this);
        recyclerViewTransactions.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTransactions.setAdapter(adapter);
        recyclerViewTransactions.setNestedScrollingEnabled(false);
    }

    // ─── LOAD TRANSACTIONS (READ) ─────────────────────────────────────────────────

    private void loadTransactions() {
        db.collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots != null) {
                        allTransactions.clear();
                        for (var doc : snapshots.getDocuments()) {
                            Transaction t = doc.toObject(Transaction.class);
                            if (t != null) {
                                t.setId(doc.getId());
                                allTransactions.add(t);
                            }
                        }
                        transactionList.clear();
                        transactionList.addAll(allTransactions);
                        adapter.notifyDataSetChanged();
                        updateStats();
                        showEmptyState(allTransactions.isEmpty());
                    }
                });
    }

    // ─── LOAD BUDGET (READ) ───────────────────────────────────────────────────────

    private void loadBudget() {
        db.collection("budget").document("current")
                .addSnapshotListener((snapshot, error) -> {
                    if (snapshot != null && snapshot.exists()) {
                        Double budget = snapshot.getDouble("totalBudget");
                        if (budget != null) {
                            totalBudget = budget;
                            updateBudgetUI();
                        }
                    }
                });
    }

    // ─── TRANSACTION DIALOG ───────────────────────────────────────────────────────

    private void showTransactionDialog(Transaction existing) {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_add_transaction, null);

        TextInputEditText etTitle =
                dialogView.findViewById(R.id.etTransactionTitle);
        TextInputEditText etAmount =
                dialogView.findViewById(R.id.etAmount);
        TextInputEditText etNotes =
                dialogView.findViewById(R.id.etNotes);
        AutoCompleteTextView spinnerCategory =
                dialogView.findViewById(R.id.spinnerCategory);
        MaterialButton btnExpense =
                dialogView.findViewById(R.id.btnTypeExpense);
        MaterialButton btnIncome =
                dialogView.findViewById(R.id.btnTypeIncome);

        String[] categories = {"Food", "Transport", "Materials",
                "Labour", "Equipment", "Income", "Other"};
        spinnerCategory.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, categories));

        boolean isEditing = existing != null;
        isExpense = !isEditing || "expense".equals(existing.getType());

        if (isEditing) {
            etTitle.setText(existing.getTitle());
            etAmount.setText(String.valueOf(Math.abs(existing.getAmount())));
            etNotes.setText(existing.getNotes());
            spinnerCategory.setText(existing.getCategory(), false);
            isExpense = "expense".equals(existing.getType());
        } else {
            spinnerCategory.setText("Food", false);
        }

        updateTypeToggle(btnExpense, btnIncome, isExpense);

        btnExpense.setOnClickListener(v -> {
            isExpense = true;
            updateTypeToggle(btnExpense, btnIncome, true);
        });
        btnIncome.setOnClickListener(v -> {
            isExpense = false;
            updateTypeToggle(btnExpense, btnIncome, false);
        });

        new AlertDialog.Builder(this)
                .setTitle(isEditing ? "Edit Transaction" : "New Transaction")
                .setView(dialogView)
                .setPositiveButton(isEditing ? "Update" : "Add", (d, w) -> {
                    String title = etTitle.getText() != null ?
                            etTitle.getText().toString().trim() : "";
                    String amountStr = etAmount.getText() != null ?
                            etAmount.getText().toString().trim() : "";

                    if (title.isEmpty() || amountStr.isEmpty()) {
                        Toast.makeText(this, "Title and amount required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double amount;
                    try {
                        amount = Double.parseDouble(amountStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid amount",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String category = spinnerCategory.getText().toString();
                    String notes = etNotes.getText() != null ?
                            etNotes.getText().toString().trim() : "";
                    String type = isExpense ? "expense" : "income";

                    if (isEditing) {
                        updateTransaction(existing.getId(), title,
                                category, amount, type, notes);
                    } else {
                        addTransaction(title, category, amount, type, notes);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateTypeToggle(MaterialButton btnExpense,
                                  MaterialButton btnIncome, boolean expenseSelected) {
        if (expenseSelected) {
            btnExpense.setBackgroundColor(0xFFEF5350);
            btnExpense.setTextColor(0xFFFFFFFF);
            btnIncome.setBackgroundColor(0x00000000);
            btnIncome.setTextColor(0xFF888888);
        } else {
            btnIncome.setBackgroundColor(0xFF4CAF50);
            btnIncome.setTextColor(0xFFFFFFFF);
            btnExpense.setBackgroundColor(0x00000000);
            btnExpense.setTextColor(0xFF888888);
        }
    }

    // ─── CRUD TRANSACTIONS ────────────────────────────────────────────────────────

    private void addTransaction(String title, String category,
                                double amount, String type, String notes) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("category", category);
        data.put("amount", amount);
        data.put("type", type);
        data.put("notes", notes);
        data.put("createdAt", Timestamp.now());

        db.collection("transactions").add(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Transaction added!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateTransaction(String id, String title, String category,
                                   double amount, String type, String notes) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("category", category);
        data.put("amount", amount);
        data.put("type", type);
        data.put("notes", notes);

        db.collection("transactions").document(id).update(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onEditTransaction(Transaction transaction) {
        showTransactionDialog(transaction);
    }

    @Override
    public void onDeleteTransaction(Transaction transaction) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Transaction")
                .setMessage("Delete \"" + transaction.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) ->
                        db.collection("transactions")
                                .document(transaction.getId()).delete()
                                .addOnSuccessListener(r -> {
                                    allTransactions.remove(transaction);
                                    transactionList.remove(transaction);
                                    adapter.notifyDataSetChanged();
                                    updateStats();
                                    showEmptyState(allTransactions.isEmpty());
                                    Toast.makeText(this, "Deleted",
                                            Toast.LENGTH_SHORT).show();
                                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── BUDGET DIALOG ────────────────────────────────────────────────────────────

    private void showBudgetDialog() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_set_budget, null);
        TextInputEditText etBudget =
                dialogView.findViewById(R.id.etBudgetAmount);

        if (totalBudget > 0) {
            etBudget.setText(String.valueOf(totalBudget));
        }

        new AlertDialog.Builder(this)
                .setTitle("Set Monthly Budget")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    String budgetStr = etBudget.getText() != null ?
                            etBudget.getText().toString().trim() : "";
                    if (budgetStr.isEmpty()) return;
                    try {
                        double budget = Double.parseDouble(budgetStr);
                        totalBudget = budget;
                        Map<String, Object> data = new HashMap<>();
                        data.put("totalBudget", budget);
                        db.collection("budget").document("current")
                                .set(data)
                                .addOnSuccessListener(r -> {
                                    updateBudgetUI();
                                    Toast.makeText(this, "Budget set!",
                                            Toast.LENGTH_SHORT).show();
                                });
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid amount",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── FILTER ──────────────────────────────────────────────────────────────────

    private void filterTransactions(String filter, MaterialButton selected) {
        int navy = 0xFF0D1F3C;
        int white = 0xFFFFFFFF;
        int transparent = 0x00000000;

        for (MaterialButton btn : new MaterialButton[]{btnFilterAll,
                btnFilterIncome, btnFilterExpense, btnFilterFood,
                btnFilterTransport, btnFilterMaterials}) {
            btn.setBackgroundColor(transparent);
            btn.setTextColor(navy);
        }
        selected.setBackgroundColor(navy);
        selected.setTextColor(white);

        List<Transaction> filtered = new ArrayList<>();
        for (Transaction t : allTransactions) {
            boolean match = filter.equals("All")
                    || filter.equals(t.getType())
                    || filter.equals(t.getCategory());
            if (match) filtered.add(t);
        }

        transactionList.clear();
        transactionList.addAll(filtered);
        adapter.notifyDataSetChanged();
        showEmptyState(filtered.isEmpty());
        tvTransactionCount.setText(String.format(Locale.getDefault(), "%d record%s",
                filtered.size(), filtered.size() != 1 ? "s" : ""));
    }

    // ─── UPDATE STATS ─────────────────────────────────────────────────────────────

    private void updateStats() {
        double income = 0, expenses = 0;
        for (Transaction t : allTransactions) {
            if (t.isIncome()) income += t.getAmount();
            else expenses += t.getAmount();
        }
        double balance = income - expenses;

        tvTotalBalance.setText(String.format(Locale.getDefault(), "£%.2f", balance));
        tvTotalIncome.setText(String.format(Locale.getDefault(), "£%.2f", income));
        tvTotalExpenses.setText(String.format(Locale.getDefault(), "£%.2f", expenses));
        tvTransactionCount.setText(String.format(Locale.getDefault(), "%d record%s",
                allTransactions.size(), allTransactions.size() != 1 ? "s" : ""));

        // Update balance color
        tvTotalBalance.setTextColor(balance >= 0 ? 0xFF4CAF50 : 0xFFEF5350);

        updateBudgetUI();
    }

    private void updateBudgetUI() {
        double expenses = 0;
        for (Transaction t : allTransactions) {
            if (!t.isIncome()) expenses += t.getAmount();
        }

        double remaining = totalBudget - expenses;
        int progress = totalBudget > 0 ?
                (int) Math.min((expenses / totalBudget) * 100, 100) : 0;

        budgetProgressBar.setProgress(progress);
        tvBudgetSpent.setText(String.format(Locale.getDefault(), "Spent: £%.2f", expenses));
        tvBudgetTotal.setText(String.format(Locale.getDefault(), "Budget: £%.2f", totalBudget));
        tvBudgetRemaining.setText(String.format(Locale.getDefault(), "£%.2f remaining", remaining));
        tvBudgetRemaining.setTextColor(remaining >= 0 ? 0xFF4CAF50 : 0xFFEF5350);

        // Warn if over budget
        if (progress >= 90 && totalBudget > 0) {
            budgetProgressBar.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(0xFFEF5350));
        } else {
            budgetProgressBar.setProgressTintList(
                    android.content.res.ColorStateList.valueOf(0xFFFCBA04));
        }
    }

    private void showEmptyState(boolean show) {
        emptyStateLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerViewTransactions.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}