package com.virtualmind.glean;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDailyLiters, editTextAwakeHours;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textWaterPerHourResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDailyLiters = findViewById(R.id.editTextDailyLiters);
        editTextAwakeHours = findViewById(R.id.editTextAwakeHours);
        btnCalculate = findViewById(R.id.btnCalculateWaterPerHour);
        btnCopy = findViewById(R.id.btnCopyWaterPerHour);
        btnShare = findViewById(R.id.btnShareWaterPerHour);
        btnReset = findViewById(R.id.btnResetWaterPerHour);
        resultCard = findViewById(R.id.resultCardWaterPerHour);
        textWaterPerHourResult = findViewById(R.id.textWaterPerHourResult);

        resultCard.setVisibility(View.VISIBLE);
        textWaterPerHourResult.setText("Liters per hour will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWaterPerHour();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWaterPerHour() {
        String litersStr = editTextDailyLiters.getText().toString().trim();
        String hoursStr = editTextAwakeHours.getText().toString().trim();

        if (litersStr.isEmpty() || hoursStr.isEmpty()) {
            Toast.makeText(this, "Enter daily liters and awake hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double liters = Double.parseDouble(litersStr);
            double hours = Double.parseDouble(hoursStr);

            if (liters < 0 || hours <= 0) {
                resultText = "Liters must be ≥ 0 and hours > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double perHour = liters / hours;
                resultText = "Water Intake: " + String.format("%.2f", perHour) + " liters/hour";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textWaterPerHourResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textWaterPerHourResult.setText("Liters per hour will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WaterPerHour Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDailyLiters.setText("");
        editTextAwakeHours.setText("");
        resultText = "";
        textWaterPerHourResult.setText("Liters per hour will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}