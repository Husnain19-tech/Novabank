package com.fintech.nova;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // 3 Seconds delay ke baad decide karein ke kahan jana hai
        new Handler(Looper.getMainLooper()).postDelayed(this::decideNextScreen, 3000);
    }

    private void decideNextScreen() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        // 1. Check karein ke user pehle se logged in hai ya nahi
        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(SplashActivity.this, DashboardActivity.class));
        }
        // 2. Check karein ke kya user ne onboarding dekh li hai?
        else if (isOnboardingFinished()) {
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
        }
        // 3. Agar naya user hai toh Onboarding dikhayein
        else {
            startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
        }

        finish(); // Splash ko finish karna zaroori hai
    }

    private boolean isOnboardingFinished() {
        SharedPreferences pref = getSharedPreferences("NovaPrefs", MODE_PRIVATE);
        return pref.getBoolean("isIntroOpened", false);
    }
}