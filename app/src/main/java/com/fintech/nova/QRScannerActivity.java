package com.fintech.nova;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.CompoundBarcodeView;
import java.util.List;

public class QRScannerActivity extends AppCompatActivity {

    private CompoundBarcodeView barcodeView;
    private boolean isScanned = false; // Taake baar baar scan na hota rahe

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        barcodeView = findViewById(R.id.barcode_scanner);

        // Scan shuru karne ka logic
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result.getText() != null && !isScanned) {
                    isScanned = true; // Scan locked

                    String scannedUserId = result.getText();

                    // Intent ke zariye data SendMoneyActivity ko bhejna
                    Intent intent = new Intent(QRScannerActivity.this, SendMoneyActivity.class);
                    intent.putExtra("RECEIVER_ID", scannedUserId);
                    startActivity(intent);

                    // Scanner activity ko khatam karna taake wapsi par camera na khula rahe
                    finish();
                }
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        barcodeView.resume();
        isScanned = false; // Resume hone par dobara scan ke liye tayyar
    }

    @Override
    protected void onPause() {
        super.onPause();
        barcodeView.pause();
    }
}