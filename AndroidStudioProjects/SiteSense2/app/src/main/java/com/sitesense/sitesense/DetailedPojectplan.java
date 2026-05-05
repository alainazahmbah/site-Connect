package com.sitesense.sitesense;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.sitesense.sitesense.R;

public class DetailedPojectplan extends AppCompatActivity {

    private ImageView backButton;
    private Button newTaskButton;
    private Button viewMoreButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detailed_pojectplan);

        // Initialize views
        backButton = findViewById(R.id.backButton);
        newTaskButton = findViewById(R.id.newTaskButton);
        viewMoreButton = findViewById(R.id.viewMoreButton);

        // Back button click listener
        backButton.setOnClickListener(v -> onBackPressed());

        // New Task button click listener
        newTaskButton.setOnClickListener(v -> onNewTaskClicked());

        // View More button click listener
        viewMoreButton.setOnClickListener(v -> onViewMoreClicked());
    }

    private void onNewTaskClicked() {
        // Handle new task creation
        // TODO: Open task creation dialog or activity
    }



    private void onViewMoreClicked() {
        // Handle view more tasks
        // TODO: Open full task list activity
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}