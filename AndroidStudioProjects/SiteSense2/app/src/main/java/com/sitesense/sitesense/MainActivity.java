package com.sitesense.sitesense;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.splash_container);

        // 1. Handle Window Insets (Edge-to-Edge)
        View mainView = findViewById(R.id.splash_container);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // 2. Initialize Views for Animation
        ImageView logo = findViewById(R.id.logoImageView);
        TextView title = findViewById(R.id.siteSenseTextView);
        TextView tagline = findViewById(R.id.taglineTextView);
        View progressBar = findViewById(R.id.loadingProgressBar);

        // 3. Set Initial States (Hidden)
        logo.setAlpha(0f);
        logo.setScaleX(0.5f);
        logo.setScaleY(0.5f);

        title.setAlpha(0f);
        title.setTranslationY(50f);

        tagline.setAlpha(0f);
        progressBar.setAlpha(0f);

        // 4. Start Animation Sequence
        // Logo: Fade in and Scale to normal size over 1.5 seconds
        logo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(1500)
                .start();

        // Title & Tagline: Fade in and Slide up after a short delay
        title.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(1000)
                .setStartDelay(500)
                .start();

        tagline.animate()
                .alpha(0.6f)
                .setDuration(1000)
                .setStartDelay(1000)
                .start();

        // Progress Bar: Fade in last
        progressBar.animate()
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(1500)
                .start();

        // 5. Transition to next Activity after 3 seconds (3000ms)
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                 Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                 finish(); // Close splash screen so user can't go back to it
            }
        }, 3000);
    }
}
