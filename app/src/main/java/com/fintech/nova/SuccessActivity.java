package com.fintech.nova;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.airbnb.lottie.LottieAnimationView;

public class SuccessActivity extends AppCompatActivity {

    private LottieAnimationView lottieSuccess;
    private Button btnDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure karein ke layout ka naam 'activity_success' hi ho
        setContentView(R.layout.activity_success);

        lottieSuccess = findViewById(R.id.lottieSuccess);
        btnDone = findViewById(R.id.btnDone);

        if (btnDone != null) {
            btnDone.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    goToDashboard();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        goToDashboard();
    }

    private void goToDashboard() {
        Intent intent = new Intent(SuccessActivity.this, DashboardActivity.class);
        // Is se pichli saari screens clear ho jayengi
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}