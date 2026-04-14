package com.fintech.nova;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnNext;
    private LinearLayout dotsLayout;
    private TextView[] dots;
    private OnboardingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check karein ke onboarding pehle dikha chuke hain ya nahi
        if (isOnboardingFinished()) {
            navigateToLogin();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        initViews();
        setupAdapter();
        setupPageCallback();

        btnNext.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem + 1 < adapter.getItemCount()) {
                viewPager.setCurrentItem(currentItem + 1, true);
            } else {
                saveOnboardingStatus(); // Ab status save karein
                navigateToLogin();
            }
        });
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btnNext);
        dotsLayout = findViewById(R.id.dotsIndicator);
    }

    private void setupAdapter() {
        adapter = new OnboardingAdapter();
        viewPager.setAdapter(adapter);
        addDots(0, adapter.getItemCount());
    }

    private void setupPageCallback() {
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                addDots(position, adapter.getItemCount());
                btnNext.setText(position == adapter.getItemCount() - 1 ? "Get Started" : "Next");
            }
        });
    }

    private void addDots(int position, int size) {
        dots = new TextView[size];
        dotsLayout.removeAllViews();
        for (int i = 0; i < size; i++) {
            dots[i] = new TextView(this);
            dots[i].setText("•");
            dots[i].setTextSize(35);
            dots[i].setTextColor(ContextCompat.getColor(this,
                    i == position ? R.color.accent : R.color.dot_inactive));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(8, 0, 8, 0);
            dots[i].setLayoutParams(params);
            dotsLayout.addView(dots[i]);
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(OnboardingActivity.this, LoginActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    // Logic: User status save karna
    private void saveOnboardingStatus() {
        SharedPreferences pref = getSharedPreferences("NovaPrefs", MODE_PRIVATE);
        pref.edit().putBoolean("isIntroOpened", true).apply();
    }

    private boolean isOnboardingFinished() {
        SharedPreferences pref = getSharedPreferences("NovaPrefs", MODE_PRIVATE);
        return pref.getBoolean("isIntroOpened", false);
    }
}