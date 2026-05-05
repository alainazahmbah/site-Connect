package com.sitesense.sitesense;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.CheckBox;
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

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class FieldManagementActivity extends AppCompatActivity
        implements IncidentAdapter.IncidentActionListener {

    // ⚠️ Get free API key at openweathermap.org
    private static final String WEATHER_API_KEY = "2ae850174ab12b65628a814c323bcb42";
    private static final String WEATHER_URL =
            "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric";

    private FirebaseFirestore db;
    private OkHttpClient httpClient;
    private Handler mainHandler;

    // UI
    private RecyclerView recyclerViewIncidents;
    private LinearLayout emptyStateLayout;
    private TextView tvCrewCount, tvVisitorCount, tvIncidentCount;
    private TextView tvWeather, tvWeatherText, tvIncidentCountLabel;
    private MaterialButton btnFilterAll, btnFilterPending, btnFilterInProgress,
            btnFilterResolved, btnFilterCritical;

    // Incident data
    private IncidentAdapter incidentAdapter;
    private List<IncidentReport> incidentList;
    private List<IncidentReport> allIncidents;

    // Crew data
    private List<CrewMember> allCrew = new ArrayList<>();

    // Visitor data
    private List<Visitor> allVisitors = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_field_management);

        db = FirebaseFirestore.getInstance();
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();
        mainHandler = new Handler(Looper.getMainLooper());

        initViews();
        initRecyclerView();
        loadIncidents();
        loadCrew();
        loadVisitors();
        loadWeather();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerViewIncidents = findViewById(R.id.recyclerViewIncidents);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        tvCrewCount = findViewById(R.id.tvCrewCount);
        tvVisitorCount = findViewById(R.id.tvVisitorCount);
        tvIncidentCount = findViewById(R.id.tvIncidentCount);
        tvWeather = findViewById(R.id.tvWeather);
        tvWeatherText = findViewById(R.id.tvWeatherText);
        tvIncidentCountLabel = findViewById(R.id.tvIncidentCountLabel);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterPending = findViewById(R.id.btnFilterPending);
        btnFilterInProgress = findViewById(R.id.btnFilterInProgress);
        btnFilterResolved = findViewById(R.id.btnFilterResolved);
        btnFilterCritical = findViewById(R.id.btnFilterCritical);

        // FAB - report incident
        FloatingActionButton fab = findViewById(R.id.fabReportIncident);
        fab.setOnClickListener(v -> showIncidentDialog(null));

        // ── Crew card tap → manage crew ──
        findViewById(R.id.tvCrewCount).setOnClickListener(v -> showManageCrewDialog());

        // ── Visitor card tap → manage visitors ──
        findViewById(R.id.tvVisitorCount).setOnClickListener(v -> showManageVisitorsDialog());

        // ── Weather card tap → search city ──
        tvWeather.setOnClickListener(v -> showWeatherSearchDialog());
        tvWeatherText.setOnClickListener(v -> showWeatherSearchDialog());

        // Filters
        btnFilterAll.setOnClickListener(v -> filterIncidents("All", btnFilterAll));
        btnFilterPending.setOnClickListener(v ->
                filterIncidents("Pending Review", btnFilterPending));
        btnFilterInProgress.setOnClickListener(v ->
                filterIncidents("In Progress", btnFilterInProgress));
        btnFilterResolved.setOnClickListener(v ->
                filterIncidents("Resolved", btnFilterResolved));
        btnFilterCritical.setOnClickListener(v ->
                filterIncidents("Critical", btnFilterCritical));
    }

    private void initRecyclerView() {
        incidentList = new ArrayList<>();
        allIncidents = new ArrayList<>();
        incidentAdapter = new IncidentAdapter(incidentList, this);
        recyclerViewIncidents.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewIncidents.setAdapter(incidentAdapter);
        recyclerViewIncidents.setNestedScrollingEnabled(false);
    }

    // ─── LOAD INCIDENTS ───────────────────────────────────────────────────────────

    private void loadIncidents() {
        db.collection("incidents")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) return;
                    if (snapshots != null) {
                        allIncidents.clear();
                        for (var doc : snapshots.getDocuments()) {
                            IncidentReport i = doc.toObject(IncidentReport.class);
                            if (i != null) {
                                i.setId(doc.getId());
                                allIncidents.add(i);
                            }
                        }
                        incidentList.clear();
                        incidentList.addAll(allIncidents);
                        incidentAdapter.notifyDataSetChanged();
                        updateIncidentStats();
                        showEmptyState(allIncidents.isEmpty());
                    }
                });
    }

    // ─── LOAD CREW ───────────────────────────────────────────────────────────────

    private void loadCrew() {
        db.collection("crew_members")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) return;
                    if (snapshots != null) {
                        allCrew.clear();
                        for (var doc : snapshots.getDocuments()) {
                            CrewMember c = doc.toObject(CrewMember.class);
                            if (c != null) {
                                c.setId(doc.getId());
                                allCrew.add(c);
                            }
                        }
                        long onSite = allCrew.stream()
                                .filter(CrewMember::isOnSite).count();
                        tvCrewCount.setText(String.valueOf(onSite));
                    }
                });
    }

    // ─── LOAD VISITORS ───────────────────────────────────────────────────────────

    private void loadVisitors() {
        db.collection("visitors")
                .orderBy("visitDate", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) return;
                    if (snapshots != null) {
                        allVisitors.clear();
                        for (var doc : snapshots.getDocuments()) {
                            Visitor v = doc.toObject(Visitor.class);
                            if (v != null) {
                                v.setId(doc.getId());
                                allVisitors.add(v);
                            }
                        }
                        tvVisitorCount.setText(String.valueOf(allVisitors.size()));
                    }
                });
    }

    // ─── MANAGE CREW DIALOG ──────────────────────────────────────────────────────

    private void showManageCrewDialog() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_manage_crew, null);

        RecyclerView rv = dialogView.findViewById(R.id.recyclerViewCrew);
        TextView tvEmpty = dialogView.findViewById(R.id.tvNoCrewYet);

        List<CrewMember> dialogCrew = new ArrayList<>(allCrew);
        CrewMemberAdapter adapter = new CrewMemberAdapter(dialogCrew,
                new CrewMemberAdapter.CrewActionListener() {
                    @Override
                    public void onEditCrew(CrewMember crew) {
                        showAddPersonDialog(true, false, crew, null,
                                null, null, null);
                    }
                    @Override
                    public void onDeleteCrew(CrewMember crew) {
                        confirmDeleteCrew(crew);
                    }
                });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        tvEmpty.setVisibility(dialogCrew.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setVisibility(dialogCrew.isEmpty() ? View.GONE : View.VISIBLE);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setNegativeButton("Close", null)
                .create();

        dialogView.findViewById(R.id.btnAddCrewMember).setOnClickListener(v -> {
            dialog.dismiss();
            showAddPersonDialog(false, false,
                    null, null, null, null, null);
        });

        dialog.show();
    }

    // ─── MANAGE VISITORS DIALOG ──────────────────────────────────────────────────

    private void showManageVisitorsDialog() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_manage_visitors, null);

        RecyclerView rv = dialogView.findViewById(R.id.recyclerViewVisitors);
        TextView tvEmpty = dialogView.findViewById(R.id.tvNoVisitorsYet);

        List<Visitor> dialogVisitors = new ArrayList<>(allVisitors);
        VisitorAdapter adapter = new VisitorAdapter(dialogVisitors,
                new VisitorAdapter.VisitorActionListener() {
                    @Override
                    public void onEditVisitor(Visitor visitor) {
                        showAddPersonDialog(true, true,
                                null, visitor, null, null, null);
                    }
                    @Override
                    public void onDeleteVisitor(Visitor visitor) {
                        confirmDeleteVisitor(visitor);
                    }
                });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        tvEmpty.setVisibility(dialogVisitors.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setVisibility(dialogVisitors.isEmpty() ? View.GONE : View.VISIBLE);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setNegativeButton("Close", null)
                .create();

        dialogView.findViewById(R.id.btnAddVisitor).setOnClickListener(v -> {
            dialog.dismiss();
            showAddPersonDialog(false, true,
                    null, null, null, null, null);
        });

        dialog.show();
    }

    // ─── ADD / EDIT PERSON DIALOG ────────────────────────────────────────────────

    private void showAddPersonDialog(boolean isEditing, boolean isVisitor,
                                     CrewMember existingCrew, Visitor existingVisitor,
                                     String n, String r, String p) {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_add_person, null);

        TextInputEditText etName = dialogView.findViewById(R.id.etPersonName);
        TextInputEditText etRole = dialogView.findViewById(R.id.etPersonRole);
        TextInputEditText etPhone = dialogView.findViewById(R.id.etPersonPhone);
        TextInputEditText etPurpose = dialogView.findViewById(R.id.etPurpose);
        CheckBox checkOnSite = dialogView.findViewById(R.id.checkBoxOnSite);
        View purposeLayout = dialogView.findViewById(R.id.purposeLayout);

        // Configure for visitor vs crew
        if (isVisitor) {
            purposeLayout.setVisibility(View.VISIBLE);
            checkOnSite.setVisibility(View.GONE);
            etRole.setHint("Company");
        } else {
            purposeLayout.setVisibility(View.GONE);
            checkOnSite.setVisibility(View.VISIBLE);
            etRole.setHint("Role / Trade");
        }

        // Pre-fill if editing
        if (isEditing && !isVisitor && existingCrew != null) {
            etName.setText(existingCrew.getName());
            etRole.setText(existingCrew.getRole());
            etPhone.setText(existingCrew.getPhone());
            checkOnSite.setChecked(existingCrew.isOnSite());
        } else if (isEditing && isVisitor && existingVisitor != null) {
            etName.setText(existingVisitor.getName());
            etRole.setText(existingVisitor.getCompany());
            etPhone.setText(existingVisitor.getPhone());
            etPurpose.setText(existingVisitor.getPurpose());
        }

        new AlertDialog.Builder(this)
                .setTitle(isEditing
                        ? (isVisitor ? "Edit Visitor" : "Edit Crew Member")
                        : (isVisitor ? "Add Visitor" : "Add Crew Member"))
                .setView(dialogView)
                .setPositiveButton(isEditing ? "Update" : "Add", (d, w) -> {
                    String name = etName.getText() != null ?
                            etName.getText().toString().trim() : "";
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String role = etRole.getText() != null ?
                            etRole.getText().toString().trim() : "";
                    String phone = etPhone.getText() != null ?
                            etPhone.getText().toString().trim() : "";
                    String purpose = etPurpose.getText() != null ?
                            etPurpose.getText().toString().trim() : "";
                    boolean onSite = checkOnSite.isChecked();

                    if (isVisitor) {
                        if (isEditing && existingVisitor != null) {
                            updateVisitor(existingVisitor.getId(),
                                    name, role, purpose, phone);
                        } else {
                            addVisitor(name, role, purpose, phone);
                        }
                    } else {
                        if (isEditing && existingCrew != null) {
                            updateCrew(existingCrew.getId(),
                                    name, role, phone, onSite);
                        } else {
                            addCrew(name, role, phone, onSite);
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── CREW CRUD ───────────────────────────────────────────────────────────────

    private void addCrew(String name, String role, String phone, boolean onSite) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("role", role);
        data.put("phone", phone);
        data.put("onSite", onSite);
        data.put("createdAt", Timestamp.now());

        db.collection("crew_members").add(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        name + " added to crew!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateCrew(String id, String name, String role,
                            String phone, boolean onSite) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("role", role);
        data.put("phone", phone);
        data.put("onSite", onSite);

        db.collection("crew_members").document(id).update(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Crew updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void confirmDeleteCrew(CrewMember crew) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Crew Member")
                .setMessage("Remove " + crew.getName() + " from crew?")
                .setPositiveButton("Remove", (d, w) ->
                        db.collection("crew_members").document(crew.getId())
                                .delete()
                                .addOnSuccessListener(r -> Toast.makeText(this,
                                        "Removed", Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── VISITOR CRUD ────────────────────────────────────────────────────────────

    private void addVisitor(String name, String company,
                            String purpose, String phone) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("company", company);
        data.put("purpose", purpose);
        data.put("phone", phone);
        data.put("visitDate", Timestamp.now());

        db.collection("visitors").add(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        name + " added as visitor!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateVisitor(String id, String name, String company,
                               String purpose, String phone) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("company", company);
        data.put("purpose", purpose);
        data.put("phone", phone);

        db.collection("visitors").document(id).update(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Visitor updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void confirmDeleteVisitor(Visitor visitor) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Visitor")
                .setMessage("Remove " + visitor.getName() + "?")
                .setPositiveButton("Remove", (d, w) ->
                        db.collection("visitors").document(visitor.getId())
                                .delete()
                                .addOnSuccessListener(r -> Toast.makeText(this,
                                        "Removed", Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── WEATHER ─────────────────────────────────────────────────────────────────

    private void loadWeather() {
        // Load last saved city from Firestore
        db.collection("site_summary").document("weather")
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String city = doc.getString("city");
                        if (city != null && !city.isEmpty()) {
                            fetchWeather(city);
                        }
                    }
                });
    }

    private void showWeatherSearchDialog() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_weather_search, null);
        TextInputEditText etCity = dialogView.findViewById(R.id.etCityName);

        new AlertDialog.Builder(this)
                .setTitle("🌤 Site Weather")
                .setView(dialogView)
                .setPositiveButton("Get Weather", (d, w) -> {
                    String city = etCity.getText() != null ?
                            etCity.getText().toString().trim() : "";
                    if (!city.isEmpty()) {
                        fetchWeather(city);
                        // Save city to Firestore
                        Map<String, Object> data = new HashMap<>();
                        data.put("city", city);
                        db.collection("site_summary")
                                .document("weather").set(data);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void fetchWeather(String city) {
        tvWeatherText.setText("Loading...");
        String url = String.format(WEATHER_URL, city, WEATHER_API_KEY);

        Request request = new Request.Builder().url(url).build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() ->
                        tvWeatherText.setText("No connection"));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String body = response.body() != null ?
                        response.body().string() : "";
                mainHandler.post(() -> {
                    try {
                        JSONObject json = new JSONObject(body);

                        if (json.has("cod") && json.getInt("cod") != 200) {
                            tvWeatherText.setText("City not found");
                            tvWeather.setText("❓");
                            return;
                        }

                        double temp = json.getJSONObject("main")
                                .getDouble("temp");
                        String description = json.getJSONArray("weather")
                                .getJSONObject(0).getString("main");
                        String cityName = json.getString("name");

                        // Weather emoji
                        String emoji = getWeatherEmoji(description);
                        tvWeather.setText(emoji);
                        tvWeatherText.setText(cityName + " " +
                                Math.round(temp) + "°C");

                    } catch (Exception e) {
                        tvWeatherText.setText("Error");
                    }
                });
            }
        });
    }

    private String getWeatherEmoji(String condition) {
        if (condition == null) return "🌤";
        switch (condition.toLowerCase()) {
            case "clear": return "☀️";
            case "clouds": return "☁️";
            case "rain":
            case "drizzle": return "🌧️";
            case "thunderstorm": return "⛈️";
            case "snow": return "❄️";
            case "mist":
            case "fog":
            case "haze": return "🌫️";
            default: return "🌤️";
        }
    }

    // ─── INCIDENT CRUD ───────────────────────────────────────────────────────────

    private void showIncidentDialog(IncidentReport existing) {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_report_incident, null);

        TextInputEditText etTitle =
                dialogView.findViewById(R.id.etIncidentTitle);
        TextInputEditText etLocation =
                dialogView.findViewById(R.id.etIncidentLocation);
        TextInputEditText etReportedBy =
                dialogView.findViewById(R.id.etReportedBy);
        TextInputEditText etDescription =
                dialogView.findViewById(R.id.etIncidentDescription);
        android.widget.AutoCompleteTextView spinnerSeverity =
                dialogView.findViewById(R.id.spinnerSeverity);
        android.widget.AutoCompleteTextView spinnerStatus =
                dialogView.findViewById(R.id.spinnerStatus);

        String[] severities = {"Low", "Medium", "High", "Critical"};
        String[] statuses = {"Pending Review", "In Progress", "Resolved"};

        spinnerSeverity.setAdapter(new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, severities));
        spinnerStatus.setAdapter(new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, statuses));

        boolean isEditing = existing != null;
        if (isEditing) {
            etTitle.setText(existing.getTitle());
            etLocation.setText(existing.getLocation());
            etReportedBy.setText(existing.getReportedBy());
            etDescription.setText(existing.getDescription());
            spinnerSeverity.setText(existing.getSeverity(), false);
            spinnerStatus.setText(existing.getStatus(), false);
        } else {
            spinnerSeverity.setText("Medium", false);
            spinnerStatus.setText("Pending Review", false);
        }

        new AlertDialog.Builder(this)
                .setTitle(isEditing ? "Edit Incident" : "Report New Incident")
                .setView(dialogView)
                .setPositiveButton(isEditing ? "Update" : "Report", (d, w) -> {
                    String title = etTitle.getText() != null ?
                            etTitle.getText().toString().trim() : "";
                    String reportedBy = etReportedBy.getText() != null ?
                            etReportedBy.getText().toString().trim() : "";
                    if (title.isEmpty() || reportedBy.isEmpty()) {
                        Toast.makeText(this,
                                "Title and reporter required",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String location = etLocation.getText() != null ?
                            etLocation.getText().toString().trim() : "";
                    String description = etDescription.getText() != null ?
                            etDescription.getText().toString().trim() : "";
                    String severity = spinnerSeverity.getText().toString();
                    String status = spinnerStatus.getText().toString();

                    if (isEditing) {
                        updateIncident(existing.getId(), title, location,
                                reportedBy, description, severity, status);
                    } else {
                        addIncident(title, location, reportedBy,
                                description, severity, status);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addIncident(String title, String location, String reportedBy,
                             String description, String severity, String status) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("location", location);
        data.put("reportedBy", reportedBy);
        data.put("description", description);
        data.put("severity", severity);
        data.put("status", status);
        data.put("createdAt", Timestamp.now());

        db.collection("incidents").add(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Incident reported!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateIncident(String id, String title, String location,
                                String reportedBy, String description,
                                String severity, String status) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("location", location);
        data.put("reportedBy", reportedBy);
        data.put("description", description);
        data.put("severity", severity);
        data.put("status", status);

        db.collection("incidents").document(id).update(data)
                .addOnSuccessListener(r -> Toast.makeText(this,
                        "Updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onEditIncident(IncidentReport incident) {
        showIncidentDialog(incident);
    }

    @Override
    public void onDeleteIncident(IncidentReport incident) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Incident")
                .setMessage("Delete \"" + incident.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) ->
                        db.collection("incidents").document(incident.getId())
                                .delete()
                                .addOnSuccessListener(r -> {
                                    allIncidents.remove(incident);
                                    incidentList.remove(incident);
                                    incidentAdapter.notifyDataSetChanged();
                                    updateIncidentStats();
                                    showEmptyState(allIncidents.isEmpty());
                                    Toast.makeText(this, "Deleted",
                                            Toast.LENGTH_SHORT).show();
                                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─── FILTER ──────────────────────────────────────────────────────────────────

    private void filterIncidents(String filter, MaterialButton selected) {
        int navy = 0xFF1B2A4A;
        int white = 0xFFFFFFFF;
        int transparent = 0x00000000;

        for (MaterialButton btn : new MaterialButton[]{btnFilterAll,
                btnFilterPending, btnFilterInProgress,
                btnFilterResolved, btnFilterCritical}) {
            btn.setBackgroundColor(transparent);
            btn.setTextColor(navy);
        }
        selected.setBackgroundColor(navy);
        selected.setTextColor(white);

        List<IncidentReport> filtered = new ArrayList<>();
        for (IncidentReport i : allIncidents) {
            boolean match = filter.equals("All")
                    || filter.equals(i.getStatus())
                    || (filter.equals("Critical") &&
                    "Critical".equals(i.getSeverity()));
            if (match) filtered.add(i);
        }

        incidentList.clear();
        incidentList.addAll(filtered);
        incidentAdapter.notifyDataSetChanged();
        showEmptyState(filtered.isEmpty());
        tvIncidentCountLabel.setText(filtered.size() + " report" +
                (filtered.size() != 1 ? "s" : ""));
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────

    private void updateIncidentStats() {
        int total = allIncidents.size();
        int pending = 0;
        for (IncidentReport i : allIncidents) {
            if ("Pending Review".equals(i.getStatus())) pending++;
        }
        tvIncidentCount.setText(String.valueOf(pending));
        tvIncidentCountLabel.setText(total + " report" + (total != 1 ? "s" : ""));
    }

    private void showEmptyState(boolean show) {
        emptyStateLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerViewIncidents.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}