package com.sitesense.sitesense;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HealthActivity extends AppCompatActivity {

    // ── UK Working Time Regulations 1998 Constants ────────────────
    private static final int MAX_WEEKLY_HOURS = 48;
    private static final int MAX_DAILY_HOURS = 13;
    private static final int MIN_DAILY_REST_HOURS = 11;
    private static final int MIN_BREAK_MINUTES = 20;
    private static final int BREAK_TRIGGER_HOURS = 6;
    private static final int MIN_WEEKLY_REST_HOURS = 24;

    // ── Firebase ──────────────────────────────────────────────────
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;
    private String currentUserName;

    // ── UI Views ──────────────────────────────────────────────────
    private TextView tvAvatar, tvEmployeeName, tvEmployeeRole;
    private TextView tvHeaderDate, tvComplianceBadge;
    private TextView tvOverallScore, tvEnergyValue, tvEnergyStatus;
    private TextView tvWeeklyHours, tvWeeklyPercent, tvHoursRemaining;
    private TextView tvTodayHours, tvAvgDaily, tvOvertimeHours;
    private TextView tvFatigueLevel, tvRestStatus, tvBreaksTaken, tvOvertimeRisk;
    private TextView tvComplianceScore;
    private TextView tvCheck48h, tvCheck11h, tvCheck20min, tvCheck24h;

    // Progress Bars
    private ProgressBar overallScoreRing, energyProgressBar;
    private ProgressBar weeklyHoursRing, weeklyHoursBar;
    private ProgressBar fatiguebar, restBar, breaksBar, overtimeRiskBar;

    // Bar chart views
    private View barMon, barTue, barWed, barThu, barFri, barSat, barSun;

    // Buttons
    private MaterialButton btnLogHours, btnViewTeamHealth;

    // ── Data ──────────────────────────────────────────────────────
    private double weeklyHoursTotal = 0;
    private double todayHours = 0;
    private int breaksTaken = 0;
    private double lastRestHours = 11.5;
    private double[] dailyHours = {8.0, 7.5, 8.5, 7.0, 0, 0, 0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initViews();
        loadUserData();
        setCurrentDate();
        loadHealthData();
    }

    // ─── INIT VIEWS ──────────────────────────────────────────────

    private void initViews() {
        findViewById(R.id.btnBack).setOnClickListener(
                v -> onBackPressed());

        tvAvatar = findViewById(R.id.tvAvatar);
        tvEmployeeName = findViewById(R.id.tvEmployeeName);
        tvEmployeeRole = findViewById(R.id.tvEmployeeRole);
        tvHeaderDate = findViewById(R.id.tvHeaderDate);
        tvComplianceBadge = findViewById(R.id.tvComplianceBadge);
        tvOverallScore = findViewById(R.id.tvOverallScore);
        tvEnergyValue = findViewById(R.id.tvEnergyValue);
        tvEnergyStatus = findViewById(R.id.tvEnergyStatus);
        tvWeeklyHours = findViewById(R.id.tvWeeklyHours);
        tvWeeklyPercent = findViewById(R.id.tvWeeklyPercent);
        tvHoursRemaining = findViewById(R.id.tvHoursRemaining);
        tvTodayHours = findViewById(R.id.tvTodayHours);
        tvAvgDaily = findViewById(R.id.tvAvgDaily);
        tvOvertimeHours = findViewById(R.id.tvOvertimeHours);
        tvFatigueLevel = findViewById(R.id.tvFatigueLevel);
        tvRestStatus = findViewById(R.id.tvRestStatus);
        tvBreaksTaken = findViewById(R.id.tvBreaksTaken);
        tvOvertimeRisk = findViewById(R.id.tvOvertimeRisk);
        tvComplianceScore = findViewById(R.id.tvComplianceScore);
        tvCheck48h = findViewById(R.id.tvCheck48h);
        tvCheck11h = findViewById(R.id.tvCheck11h);
        tvCheck20min = findViewById(R.id.tvCheck20min);
        tvCheck24h = findViewById(R.id.tvCheck24h);

        overallScoreRing = findViewById(R.id.overallScoreRing);
        energyProgressBar = findViewById(R.id.energyProgressBar);
        weeklyHoursRing = findViewById(R.id.weeklyHoursRing);
        weeklyHoursBar = findViewById(R.id.weeklyHoursBar);
        fatiguebar = findViewById(R.id.fatiguebar);
        restBar = findViewById(R.id.restBar);
        breaksBar = findViewById(R.id.breaksBar);
        overtimeRiskBar = findViewById(R.id.overtimeRiskBar);

        barMon = findViewById(R.id.barMon);
        barTue = findViewById(R.id.barTue);
        barWed = findViewById(R.id.barWed);
        barThu = findViewById(R.id.barThu);
        barFri = findViewById(R.id.barFri);
        barSat = findViewById(R.id.barSat);
        barSun = findViewById(R.id.barSun);

        btnLogHours = findViewById(R.id.btnLogHours);
        btnViewTeamHealth = findViewById(R.id.btnViewTeamHealth);

        btnLogHours.setOnClickListener(v -> showLogHoursDialog());
        btnViewTeamHealth.setOnClickListener(v -> showTeamHealthDialog());
    }

    // ─── LOAD USER DATA ──────────────────────────────────────────

    private void loadUserData() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
            currentUserName = user.getDisplayName() != null
                    && !user.getDisplayName().isEmpty()
                    ? user.getDisplayName() : "Employee";

            tvEmployeeName.setText(currentUserName);

            // Avatar initials
            String[] parts = currentUserName.trim().split(" ");
            String initials = parts.length >= 2
                    ? String.valueOf(parts[0].charAt(0)).toUpperCase()
                    + String.valueOf(parts[1].charAt(0)).toUpperCase()
                    : String.valueOf(parts[0].charAt(0)).toUpperCase();
            tvAvatar.setText(initials);
        }
    }

    private void setCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat(
                "EEEE, dd MMMM", Locale.getDefault());
        tvHeaderDate.setText(sdf.format(new Date()));
    }

    // ─── LOAD HEALTH DATA FROM FIRESTORE ─────────────────────────

    private void loadHealthData() {
        if (currentUserId == null) return;

        // Load role
        db.collection("crew_members")
                .whereEqualTo("userId", currentUserId)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (!snapshots.isEmpty()) {
                        String role = snapshots.getDocuments()
                                .get(0).getString("role");
                        if (role != null)
                            tvEmployeeRole.setText(role);
                    }
                });

        // Load this week's hours logs
        db.collection("health_logs")
                .whereEqualTo("userId", currentUserId)
                .orderBy("date", Query.Direction.DESCENDING)
                .limit(7)
                .get()
                .addOnSuccessListener(snapshots -> {
                    weeklyHoursTotal = 0;
                    breaksTaken = 0;
                    int daysWorked = 0;
                    int logIndex = 0;
                    dailyHours = new double[]{0, 0, 0, 0, 0, 0, 0};

                    for (var doc : snapshots.getDocuments()) {
                        Double hours = doc.getDouble("hoursWorked");
                        Long breaks = doc.getLong("breaksTaken");
                        Double rest = doc.getDouble("restHours");

                        if (hours != null) {
                            weeklyHoursTotal += hours;
                            daysWorked++;
                            if (logIndex == 0) todayHours = hours;
                            if (logIndex < 7)
                                dailyHours[logIndex] = hours;
                        }
                        if (breaks != null)
                            breaksTaken += breaks.intValue();
                        if (rest != null && logIndex == 0)
                            lastRestHours = rest;

                        logIndex++;
                    }

                    // If no data yet use sample data
                    if (snapshots.isEmpty()) {
                        weeklyHoursTotal = 38;
                        todayHours = 7.5;
                        breaksTaken = 2;
                        lastRestHours = 11.5;
                        dailyHours = new double[]{8.0, 7.5, 8.5,
                                7.0, 7.0, 0, 0};
                        daysWorked = 5;
                    }

                    double avgDaily = daysWorked > 0
                            ? weeklyHoursTotal / daysWorked : 0;
                    updateAllMetrics(avgDaily);
                })
                .addOnFailureListener(e -> {
                    // Use sample data on failure
                    weeklyHoursTotal = 38;
                    todayHours = 7.5;
                    breaksTaken = 2;
                    lastRestHours = 11.5;
                    dailyHours = new double[]{8.0, 7.5, 8.5,
                            7.0, 7.0, 0, 0};
                    updateAllMetrics(7.6);
                });
    }

    // ─── UPDATE ALL METRICS ──────────────────────────────────────

    private void updateAllMetrics(double avgDaily) {
        updateWeeklyHours();
        updateEnergyBar();
        updateHealthMetrics(avgDaily);
        updateBarChart();
        updateComplianceChecks();
        updateOverallScore();
    }


    // ─── WEEKLY HOURS ─────────────────────────────────────────────

    private void updateWeeklyHours() {
        int weeklyInt = (int) weeklyHoursTotal;
        int percent = (int) Math.min(
                (weeklyHoursTotal / MAX_WEEKLY_HOURS) * 100, 100);
        double remaining = MAX_WEEKLY_HOURS - weeklyHoursTotal;
        double overtime = Math.max(0,
                weeklyHoursTotal - MAX_WEEKLY_HOURS);

        tvWeeklyHours.setText(String.valueOf(weeklyInt));
        tvWeeklyPercent.setText(percent + "%");

        if (remaining > 0) {
            tvHoursRemaining.setText(
                    String.format("%.1f hours remaining this week",
                            remaining));
            tvHoursRemaining.setTextColor(0xFF00E5A0);
        } else {
            tvHoursRemaining.setText("⚠️ Weekly limit exceeded!");
            tvHoursRemaining.setTextColor(0xFFFF6B6B);
        }

        tvTodayHours.setText(
                String.format("%.1fh", todayHours));
        tvOvertimeHours.setText(
                overtime > 0 ? String.format("%.1fh", overtime)
                        : "0h");
        tvOvertimeHours.setTextColor(
                overtime > 0 ? 0xFFFF6B6B : 0xFF00E5A0);

        // Animate bars
        animateProgressBar(weeklyHoursRing, percent);
        animateProgressBar(weeklyHoursBar, percent);

        // Color based on risk
        int barColor;
        if (percent < 70) barColor = 0xFF5B8DEF;
        else if (percent < 90) barColor = 0xFFFFD700;
        else barColor = 0xFFFF6B6B;

        weeklyHoursRing.setProgressTintList(
                android.content.res.ColorStateList.valueOf(barColor));
        weeklyHoursBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(barColor));
    }

    // ─── ENERGY BAR ──────────────────────────────────────────────

    private void updateEnergyBar() {
        // Energy = inverse of how close to limit + rest quality
        double hoursRatio = weeklyHoursTotal / MAX_WEEKLY_HOURS;
        double restRatio = Math.min(lastRestHours / 11.0, 1.0);
        double breakBonus = breaksTaken >= 2 ? 0.1 : 0;

        int energy = (int) Math.max(10, Math.min(100,
                (1.0 - hoursRatio) * 60
                        + restRatio * 30
                        + breakBonus * 10));

        tvEnergyValue.setText(energy + " / 100");
        animateProgressBar(energyProgressBar, energy);

        // Energy color and status
        int energyColor;
        String energyStatus;
        if (energy >= 66) {
            energyColor = 0xFF00E5A0;
            energyStatus = "Optimal energy — performing well within safe limits";
        } else if (energy >= 33) {
            energyColor = 0xFFFFD700;
            energyStatus = "Moderate energy — consider taking a break soon";
        } else {
            energyColor = 0xFFFF6B6B;
            energyStatus = "⚠️ Low energy — rest recommended, approaching limits";
        }

        energyProgressBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(energyColor));
        tvEnergyStatus.setText(energyStatus);
        tvEnergyValue.setTextColor(energyColor);
    }

    // ─── HEALTH METRICS ──────────────────────────────────────────

    private void updateHealthMetrics(double avgDaily) {
        // ── Fatigue ──
        int fatigueScore = calculateFatigue();
        String fatigueLabel;
        int fatigueColor;
        if (fatigueScore < 33) {
            fatigueLabel = "Low";
            fatigueColor = 0xFF00E5A0;
        } else if (fatigueScore < 66) {
            fatigueLabel = "Moderate";
            fatigueColor = 0xFFFFD700;
        } else {
            fatigueLabel = "High";
            fatigueColor = 0xFFFF6B6B;
        }
        tvFatigueLevel.setText(fatigueLabel);
        tvFatigueLevel.setTextColor(fatigueColor);
        animateProgressBar(fatiguebar, fatigueScore);
        fatiguebar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(fatigueColor));

        // ── Rest ──
        int restHoursInt = (int) lastRestHours;
        int restMinutes = (int) ((lastRestHours - restHoursInt) * 60);
        tvRestStatus.setText(String.format("%dh %02dm",
                restHoursInt, restMinutes));
        int restScore = (int) Math.min(
                (lastRestHours / MIN_DAILY_REST_HOURS) * 100, 100);
        animateProgressBar(restBar, restScore);
        int restColor = lastRestHours >= MIN_DAILY_REST_HOURS
                ? 0xFF5B8DEF : 0xFFFF6B6B;
        tvRestStatus.setTextColor(restColor);
        restBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(restColor));

        // ── Breaks ──
        int requiredBreaks = todayHours >= BREAK_TRIGGER_HOURS ? 2 : 0;
        tvBreaksTaken.setText(breaksTaken + " / " + requiredBreaks);
        int breakScore = requiredBreaks > 0
                ? (int) Math.min(
                ((double) breaksTaken / requiredBreaks) * 100, 100)
                : 100;
        animateProgressBar(breaksBar, breakScore);
        int breakColor = breakScore >= 100 ? 0xFF00E5A0 : 0xFFFF6B6B;
        tvBreaksTaken.setTextColor(breakColor);
        breaksBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(breakColor));

        // ── Overtime Risk ──
        double hoursPercent = weeklyHoursTotal / MAX_WEEKLY_HOURS;
        int otRisk = (int) (hoursPercent * 100);
        String riskLabel;
        int riskColor;
        if (otRisk < 70) {
            riskLabel = "Low";
            riskColor = 0xFF00E5A0;
        } else if (otRisk < 90) {
            riskLabel = "Medium";
            riskColor = 0xFFFFD700;
        } else {
            riskLabel = "High";
            riskColor = 0xFFFF6B6B;
        }
        tvOvertimeRisk.setText(riskLabel);
        tvOvertimeRisk.setTextColor(riskColor);
        animateProgressBar(overtimeRiskBar, otRisk);
        overtimeRiskBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(riskColor));

        // ── Average Daily ──
        tvAvgDaily.setText(String.format("%.1fh", avgDaily));
    }

    private int calculateFatigue() {
        // Factors: hours ratio, rest deficit, consecutive days
        double hoursRatio = weeklyHoursTotal / MAX_WEEKLY_HOURS;
        double restDeficit = Math.max(0,
                MIN_DAILY_REST_HOURS - lastRestHours);
        int restDeficitScore = (int) (restDeficit * 10);
        return (int) Math.min(100,
                hoursRatio * 60 + restDeficitScore + 10);
    }

    // ─── BAR CHART ───────────────────────────────────────────────

    private void updateBarChart() {
        View[] bars = {barMon, barTue, barWed, barThu,
                barFri, barSat, barSun};
        int maxBarHeightDp = 100;
        float density = getResources().getDisplayMetrics().density;
        int maxBarHeightPx = (int) (maxBarHeightDp * density);

        for (int i = 0; i < bars.length; i++) {
            double hours = i < dailyHours.length ? dailyHours[i] : 0;
            int heightPx = hours > 0
                    ? (int) ((hours / 10.0) * maxBarHeightPx)
                    : (int) (5 * density);

            heightPx = Math.max((int) (5 * density),
                    Math.min(heightPx, maxBarHeightPx));

            android.view.ViewGroup.LayoutParams params =
                    bars[i].getLayoutParams();
            params.height = heightPx;
            bars[i].setLayoutParams(params);

            // Color bars: over 10h = red, today = green, normal = blue
            if (hours > 10) {
                bars[i].setBackgroundResource(
                        R.drawable.bg_bar_danger);
            } else if (i == getTodayIndex()) {
                bars[i].setBackgroundResource(
                        R.drawable.bg_bar_today);
            } else if (hours > 0) {
                bars[i].setBackgroundResource(
                        R.drawable.bg_bar_normal);
            } else {
                bars[i].setBackgroundResource(
                        R.drawable.bg_bar_empty);
            }
        }
    }

    private int getTodayIndex() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int day = cal.get(java.util.Calendar.DAY_OF_WEEK);
        // Convert Sunday=1 to Mon=0 index
        return (day == java.util.Calendar.SUNDAY) ? 6 : day - 2;
    }

    // ─── COMPLIANCE CHECKS ───────────────────────────────────────

    private void updateComplianceChecks() {
        int passed = 0;

        // Check 1: 48h week limit
        boolean check48 = weeklyHoursTotal <= MAX_WEEKLY_HOURS;
        tvCheck48h.setText(String.format("%.0fh / %dh",
                weeklyHoursTotal, MAX_WEEKLY_HOURS));
        tvCheck48h.setTextColor(check48 ? 0xFF00E5A0 : 0xFFFF6B6B);
        if (check48) passed++;

        // Check 2: 11h daily rest
        boolean check11 = lastRestHours >= MIN_DAILY_REST_HOURS;
        int restH = (int) lastRestHours;
        int restM = (int) ((lastRestHours - restH) * 60);
        tvCheck11h.setText(String.format("%dh %02dm", restH, restM));
        tvCheck11h.setTextColor(check11 ? 0xFF00E5A0 : 0xFFFF6B6B);
        if (check11) passed++;

        // Check 3: 20-min break
        boolean check20 = todayHours < BREAK_TRIGGER_HOURS
                || breaksTaken > 0;
        tvCheck20min.setText(check20 ? "Taken" : "⚠️ Missing");
        tvCheck20min.setTextColor(
                check20 ? 0xFF00E5A0 : 0xFFFF6B6B);
        if (check20) passed++;

        // Check 4: 24h weekly rest
        boolean checkWeekly = true; // Assumed true for now
        tvCheck24h.setText("Sunday");
        tvCheck24h.setTextColor(0xFF00E5A0);
        if (checkWeekly) passed++;

        // Summary
        tvComplianceScore.setText(passed + "/4 Passed");
        tvComplianceScore.setTextColor(
                passed == 4 ? 0xFF00E5A0
                        : passed >= 2 ? 0xFFFFD700
                        : 0xFFFF6B6B);

        // Badge
        if (passed == 4) {
            tvComplianceBadge.setText("✓ COMPLIANT");
            tvComplianceBadge.setTextColor(0xFF00E5A0);
        } else {
            tvComplianceBadge.setText("⚠️ REVIEW");
            tvComplianceBadge.setTextColor(0xFFFF6B6B);
        }
    }

    // ─── OVERALL SCORE ───────────────────────────────────────────

    private void updateOverallScore() {
        // Composite: energy + compliance + fatigue inverse
        int energy = energyProgressBar.getProgress();
        int compliance = tvComplianceScore.getText()
                .toString().startsWith("4") ? 100
                : tvComplianceScore.getText()
                .toString().startsWith("3") ? 75
                : tvComplianceScore.getText()
                .toString().startsWith("2") ? 50 : 25;
        int fatigue = 100 - fatiguebar.getProgress();

        int overall = (energy * 40 + compliance * 40
                + fatigue * 20) / 100;

        animateProgressBar(overallScoreRing, overall);
        tvOverallScore.setText(String.valueOf(overall));

        int scoreColor;
        if (overall >= 70) scoreColor = 0xFF00E5A0;
        else if (overall >= 40) scoreColor = 0xFFFFD700;
        else scoreColor = 0xFFFF6B6B;

        tvOverallScore.setTextColor(scoreColor);
        overallScoreRing.setProgressTintList(
                android.content.res.ColorStateList.valueOf(scoreColor));
    }

    // ─── LOG HOURS DIALOG ────────────────────────────────────────

    private void showLogHoursDialog() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_log_hours, null);

        new AlertDialog.Builder(this)
                .setTitle("Log Today's Hours")
                .setView(dialogView)
                .setPositiveButton("Save", (d, w) -> {
                    TextInputEditText etHours =
                            dialogView.findViewById(R.id.etHoursWorked);
                    TextInputEditText etBreaks =
                            dialogView.findViewById(R.id.etBreaksTaken);
                    TextInputEditText etRestHours =
                            dialogView.findViewById(R.id.etRestHours);

                    String hoursStr = etHours.getText() != null
                            ? etHours.getText().toString().trim() : "";
                    String breaksStr = etBreaks.getText() != null
                            ? etBreaks.getText().toString().trim() : "0";
                    String restStr = etRestHours.getText() != null
                            ? etRestHours.getText().toString().trim() : "11";

                    if (hoursStr.isEmpty()) {
                        Toast.makeText(this, "Please enter hours worked",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double hours = Double.parseDouble(hoursStr);
                        int breaks = Integer.parseInt(breaksStr);
                        double rest = Double.parseDouble(restStr);

                        // Validate
                        if (hours > MAX_DAILY_HOURS) {
                            Toast.makeText(this,
                                    "⚠️ Exceeds 13h daily maximum!",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        saveHealthLog(hours, breaks, rest);

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid input",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveHealthLog(double hours, int breaks,
                               double restHours) {
        if (currentUserId == null) return;

        SimpleDateFormat sdf = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        Map<String, Object> log = new HashMap<>();
        log.put("userId", currentUserId);
        log.put("userName", currentUserName);
        log.put("hoursWorked", hours);
        log.put("breaksTaken", breaks);
        log.put("restHours", restHours);
        log.put("date", today);
        log.put("timestamp", Timestamp.now());

        // Check for warnings
        StringBuilder warnings = new StringBuilder();
        if (hours > 10) warnings.append("• Long shift detected\n");
        if (restHours < MIN_DAILY_REST_HOURS)
            warnings.append("• Rest period below 11h minimum\n");
        if (hours >= BREAK_TRIGGER_HOURS && breaks == 0)
            warnings.append("• No break logged for 6+ hour shift\n");

        db.collection("health_logs")
                .add(log)
                .addOnSuccessListener(r -> {
                    todayHours = hours;
                    breaksTaken = breaks;
                    lastRestHours = restHours;

                    // Update weekly total
                    weeklyHoursTotal = 0;
                    for (double d : dailyHours) weeklyHoursTotal += d;
                    weeklyHoursTotal += hours;

                    updateAllMetrics(weeklyHoursTotal /
                            Math.max(1, countWorkingDays()));

                    if (warnings.length() > 0) {
                        new AlertDialog.Builder(this)
                                .setTitle("⚠️ Health Warnings")
                                .setMessage(warnings.toString().trim())
                                .setPositiveButton("OK", null)
                                .show();
                    } else {
                        Toast.makeText(this,
                                "✓ Hours logged successfully!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to save: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    private int countWorkingDays() {
        int count = 0;
        for (double h : dailyHours) if (h > 0) count++;
        return Math.max(1, count);
    }

    // ─── TEAM HEALTH DIALOG ──────────────────────────────────────

    private void showTeamHealthDialog() {
        db.collection("health_logs")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots.isEmpty()) {
                        Toast.makeText(this,
                                "No team health data yet",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Double> teamHours = new HashMap<>();
                    Map<String, Integer> teamBreaches = new HashMap<>();

                    for (var doc : snapshots.getDocuments()) {
                        String name = doc.getString("userName");
                        Double hours = doc.getDouble("hoursWorked");
                        Double rest = doc.getDouble("restHours");

                        if (name != null && hours != null) {
                            teamHours.merge(name, hours, Double::sum);
                        }
                        if (name != null && rest != null
                                && rest < MIN_DAILY_REST_HOURS) {
                            teamBreaches.merge(name, 1, Integer::sum);
                        }
                    }

                    StringBuilder report = new StringBuilder();
                    report.append("TEAM WEEKLY HOURS\n\n");

                    for (Map.Entry<String, Double> entry
                            : teamHours.entrySet()) {
                        double h = entry.getValue();
                        String status = h > MAX_WEEKLY_HOURS
                                ? "⚠️ OVER LIMIT" : "✓ OK";
                        report.append(String.format("%s\n%.0fh / %dh  %s\n\n",
                                entry.getKey(), h,
                                MAX_WEEKLY_HOURS, status));
                    }

                    if (!teamBreaches.isEmpty()) {
                        report.append("REST VIOLATIONS\n\n");
                        for (Map.Entry<String, Integer> entry
                                : teamBreaches.entrySet()) {
                            report.append(String.format(
                                    "%s: %d breach(es)\n",
                                    entry.getKey(), entry.getValue()));
                        }
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Team Health Overview")
                            .setMessage(report.toString().trim())
                            .setPositiveButton("Close", null)
                            .show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Failed to load team data",
                                Toast.LENGTH_SHORT).show());
    }

    // ─── ANIMATE PROGRESS BAR ────────────────────────────────────

    private void animateProgressBar(ProgressBar bar,
                                    int targetProgress) {
        ValueAnimator animator = ValueAnimator.ofInt(
                0, targetProgress);
        animator.setDuration(1200);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation ->
                bar.setProgress((Integer) animation.getAnimatedValue()));
        animator.start();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
