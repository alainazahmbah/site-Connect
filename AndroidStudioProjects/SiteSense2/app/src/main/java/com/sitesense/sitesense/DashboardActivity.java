package com.sitesense.sitesense;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private TextView welcomeText;
    private TextView dateText;
    private ImageView notificationIcon;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // ── Module Cards ──────────────────────────────────────────────
        MaterialCardView projectPlanningCard =
                findViewById(R.id.projectPlanningCard);
        MaterialCardView documentManagementCard =
                findViewById(R.id.documentManagementCard);
        MaterialCardView communicationCard =
                findViewById(R.id.communicationCard);
        MaterialCardView financeCard =
                findViewById(R.id.financeCard);
        MaterialCardView fieldManagementCard =
                findViewById(R.id.fieldManagementCard);
        MaterialCardView qualityManagementCard =
                findViewById(R.id.qualityManagementCard);

        // ── Stacked Cards ─────────────────────────────────────────────
        MaterialCardView healthCard =
                findViewById(R.id.healthCard);
        MaterialCardView activeProjectCard =
                findViewById(R.id.activeProjectCard);

        // ── Module Card Click Listeners ───────────────────────────────
        projectPlanningCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        ProjectPlanningActivity.class)));

        documentManagementCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        DocumentManagementActivity.class)));

        communicationCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        CommunicationActivity.class)));

        financeCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        FinanceActivity.class)));

        fieldManagementCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        FieldManagementActivity.class)));

        qualityManagementCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        EquipmentInventoryActivity.class)));

        // ── Stacked Card Click Listeners ──────────────────────────────
        healthCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        HealthActivity.class)));

        activeProjectCard.setOnClickListener(v ->
                startActivity(new Intent(this,
                        ProjectPlanningActivity.class)));

        // ── Header ────────────────────────────────────────────────────
        welcomeText = findViewById(R.id.welcomeText);
        dateText = findViewById(R.id.dateText);
        notificationIcon = findViewById(R.id.notificationIcon);

        mAuth = FirebaseAuth.getInstance();
        setCurrentDate();
        loadUserNameFromAuth();

        notificationIcon.setOnClickListener(v ->
                startActivity(new Intent(this,
                        NotificationsActivity.class)));

        // ── Bottom Navigation ─────────────────────────────────────────
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;

            } else if (id == R.id.nav_projects) {
                startActivity(new Intent(this,
                        ProjectPlanningActivity.class));
                return true;

            } else if (id == R.id.nav_forms) {
                startActivity(new Intent(this,
                        DocumentManagementActivity.class));
                return true;

            } else if (id == R.id.nav_profile) {
                showProfileDialog();
                return true;
            }

            return false;
        });

        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    // ── Date ──────────────────────────────────────────────────────

    private void setCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(
                "EEEE, dd MMMM", Locale.getDefault());
        dateText.setText(sdf.format(new Date()));
    }

    // ── User Name ─────────────────────────────────────────────────

    private void loadUserNameFromAuth() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String displayName = currentUser.getDisplayName();
            if (displayName != null && !displayName.isEmpty()) {
                welcomeText.setText("Hello, " + displayName);
            } else {
                welcomeText.setText("Hello, User");
            }
        } else {
            welcomeText.setText("Hello, Guest");
        }
    }

    // ── Profile Dialog ────────────────────────────────────────────

    private void showProfileDialog() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String name = user.getDisplayName() != null
                && !user.getDisplayName().isEmpty()
                ? user.getDisplayName() : "User";
        String email = user.getEmail() != null
                ? user.getEmail() : "No email";

        new AlertDialog.Builder(this)
                .setTitle("👤 Profile")
                .setMessage(
                        "Name: " + name + "\n" +
                                "Email: " + email + "\n\n" +
                                "App: SiteSense v1.0\n" +
                                "Role: Site Manager"
                )
                .setPositiveButton("Close", null)
                .setNegativeButton("Sign Out", (d, w) -> {
                    mAuth.signOut();
                    startActivity(new Intent(this,
                            MainActivity.class));
                    finish();
                })
                .show();
    }
}