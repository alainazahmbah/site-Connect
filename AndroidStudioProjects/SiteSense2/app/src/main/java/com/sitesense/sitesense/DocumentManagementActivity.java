package com.sitesense.sitesense;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DocumentManagementActivity extends AppCompatActivity
        implements DocumentAdapter.DocumentActionListener {

    private static final int REQUEST_FILE_PICK = 100;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseAuth auth;

    // UI
    private RecyclerView recyclerViewDocuments;
    private TextInputEditText etSearch;
    private ProgressBar progressBar;
    private LinearLayout emptyStateLayout;
    private TextView tvDocumentCount;

    // Category filter buttons
    private MaterialButton btnAll, btnDrawings, btnPermits,
            btnContracts, btnReports, btnOther;

    // Adapter
    private DocumentAdapter adapter;
    private List<Document> documentList;
    private String currentCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_management);

        // Init Firebase
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        auth = FirebaseAuth.getInstance();

        initViews();
        initRecyclerView();
        loadDocuments();
    }

    // ─── INIT VIEWS ──────────────────────────────────────────────────────────────

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewDocuments = findViewById(R.id.recyclerViewDocuments);
        etSearch = findViewById(R.id.etSearch);
        progressBar = findViewById(R.id.progressBar);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        tvDocumentCount = findViewById(R.id.tvDocumentCount);

        // Category buttons
        btnAll = findViewById(R.id.btnAll);
        btnDrawings = findViewById(R.id.btnDrawings);
        btnPermits = findViewById(R.id.btnPermits);
        btnContracts = findViewById(R.id.btnContracts);
        btnReports = findViewById(R.id.btnReports);
        btnOther = findViewById(R.id.btnOther);

        // FAB upload
        FloatingActionButton fabUpload = findViewById(R.id.fabUpload);
        fabUpload.setOnClickListener(v -> showUploadDialog());

        // Search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Category filter clicks
        btnAll.setOnClickListener(v -> filterByCategory("All", btnAll));
        btnDrawings.setOnClickListener(v -> filterByCategory("Drawings", btnDrawings));
        btnPermits.setOnClickListener(v -> filterByCategory("Permits", btnPermits));
        btnContracts.setOnClickListener(v -> filterByCategory("Contracts", btnContracts));
        btnReports.setOnClickListener(v -> filterByCategory("Reports", btnReports));
        btnOther.setOnClickListener(v -> filterByCategory("Other", btnOther));
    }

    private void initRecyclerView() {
        documentList = new ArrayList<>();
        adapter = new DocumentAdapter(documentList, this);
        recyclerViewDocuments.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewDocuments.setAdapter(adapter);
    }

    // ─── LOAD DOCUMENTS (READ) ───────────────────────────────────────────────────

    private void loadDocuments() {
        showLoading(true);

        db.collection("documents")
                .orderBy("uploadedAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    showLoading(false);

                    if (error != null) {
                        Toast.makeText(this, "Error loading documents: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (snapshots != null) {
                        List<Document> newList = new ArrayList<>();
                        for (var doc : snapshots.getDocuments()) {
                            Document document = doc.toObject(Document.class);
                            if (document != null) {
                                document.setId(doc.getId());
                                newList.add(document);
                            }
                        }
                        adapter.updateList(newList);
                        updateDocumentCount(newList.size());
                        showEmptyState(newList.isEmpty());
                    }
                });
    }

    // ─── UPLOAD DOCUMENT (CREATE) ─────────────────────────────────────────────────

    private void showUploadDialog() {
        // Category picker dialog
        String[] categories = {"Drawings", "Permits", "Contracts", "Reports", "Other"};

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_upload_document, null);
        AutoCompleteTextView spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(categoryAdapter);
        spinnerCategory.setText(categories[0], false);

        new AlertDialog.Builder(this)
                .setTitle("Select Category")
                .setView(dialogView)
                .setPositiveButton("Choose File", (dialog, which) -> {
                    String selectedCategory = spinnerCategory.getText().toString();
                    openFilePicker(selectedCategory);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String pendingCategory = "Other";

    private void openFilePicker(String category) {
        pendingCategory = category;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "application/vnd.ms-excel",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "image/jpeg", "image/png"
        };
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQUEST_FILE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_FILE_PICK && resultCode == RESULT_OK && data != null) {
            Uri fileUri = data.getData();
            if (fileUri != null) {
                uploadFileToFirebase(fileUri, pendingCategory);
            }
        }
    }

    private void uploadFileToFirebase(Uri fileUri, String category) {
        showLoading(true);

        String fileName = getFileName(fileUri);
        String fileType = getFileExtension(fileName);
        long fileSize = getFileSize(fileUri);
        
        String tempUser = auth.getCurrentUser() != null ?
                auth.getCurrentUser().getDisplayName() : "Unknown";
        if (tempUser == null || tempUser.isEmpty()) {
            tempUser = auth.getCurrentUser() != null ?
                    auth.getCurrentUser().getEmail() : "Unknown";
        }
        final String currentUser = tempUser;

        String storagePath = "documents/" + category + "/" +
                System.currentTimeMillis() + "_" + fileName;

        StorageReference storageRef = storage.getReference().child(storagePath);

        // Upload file to Firebase Storage
        storageRef.putFile(fileUri)
                .addOnProgressListener(snapshot -> {
                    double progress = (100.0 * snapshot.getBytesTransferred())
                            / snapshot.getTotalByteCount();
                    Toast.makeText(this,
                            "Uploading: " + (int) progress + "%",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnSuccessListener(taskSnapshot -> {
                    // Get download URL
                    storageRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                        // Save metadata to Firestore
                        saveDocumentToFirestore(
                                fileName, category, downloadUri.toString(),
                                fileType, currentUser, fileSize, storagePath
                        );
                    });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Upload failed: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void saveDocumentToFirestore(String name, String category, String fileUrl,
                                         String fileType, String uploadedBy,
                                         long fileSize, String storagePath) {
        Map<String, Object> docData = new HashMap<>();
        docData.put("name", name);
        docData.put("category", category);
        docData.put("fileUrl", fileUrl);
        docData.put("fileType", fileType);
        docData.put("uploadedBy", uploadedBy);
        docData.put("fileSize", fileSize);
        docData.put("uploadedAt", Timestamp.now());
        docData.put("storagePath", storagePath);

        db.collection("documents")
                .add(docData)
                .addOnSuccessListener(ref -> {
                    showLoading(false);
                    Toast.makeText(this, "Document uploaded successfully!",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to save document: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // ─── OPEN DOCUMENT (READ) ────────────────────────────────────────────────────

    @Override
    public void onOpenDocument(Document document) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(document.getFileUrl()));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No app found to open this file", Toast.LENGTH_SHORT).show();
        }
    }

    // ─── DELETE DOCUMENT (DELETE) ────────────────────────────────────────────────

    @Override
    public void onDeleteDocument(Document document) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Document")
                .setMessage("Are you sure you want to delete \"" + document.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> deleteDocument(document))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteDocument(Document document) {
        showLoading(true);

        // Delete from Firebase Storage first
        StorageReference storageRef = storage.getReference()
                .child(document.getStoragePath());

        storageRef.delete()
                .addOnSuccessListener(unused -> {
                    // Then delete from Firestore
                    db.collection("documents")
                            .document(document.getId())
                            .delete()
                            .addOnSuccessListener(unused2 -> {
                                showLoading(false);
                                adapter.removeDocument(document);
                                Toast.makeText(this, "Document deleted",
                                        Toast.LENGTH_SHORT).show();
                                showEmptyState(documentList.isEmpty());
                            })
                            .addOnFailureListener(e -> {
                                showLoading(false);
                                Toast.makeText(this, "Failed to delete: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to delete file: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    // ─── CATEGORY FILTER ─────────────────────────────────────────────────────────

    private void filterByCategory(String category, MaterialButton selectedBtn) {
        currentCategory = category;

        // Reset all buttons
        int defaultColor = getResources().getColor(android.R.color.white, null);
        int defaultTextColor = getResources().getColor(R.color.primary, null);
        int selectedColor = getResources().getColor(R.color.primary, null);

        for (MaterialButton btn : new MaterialButton[]{
                btnAll, btnDrawings, btnPermits, btnContracts, btnReports, btnOther}) {
            btn.setBackgroundColor(defaultColor);
            btn.setTextColor(selectedColor);
        }

        // Highlight selected
        selectedBtn.setBackgroundColor(selectedColor);
        selectedBtn.setTextColor(defaultColor);

        adapter.filterByCategory(category);
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(
                    uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx != -1) result = cursor.getString(idx);
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result != null ? result.lastIndexOf('/') : -1;
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result != null ? result : "unknown_file";
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "unknown";
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    private long getFileSize(Uri uri) {
        try (Cursor cursor = getContentResolver().query(
                uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (idx != -1) return cursor.getLong(idx);
            }
        }
        return 0;
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showEmptyState(boolean show) {
        emptyStateLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerViewDocuments.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void updateDocumentCount(int count) {
        tvDocumentCount.setText(count + " document" + (count != 1 ? "s" : ""));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}