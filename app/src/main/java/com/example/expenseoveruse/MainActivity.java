package com.example.expenseoveruse;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editAllowed, editActual;
    private TextView textResult;
    private AppCompatButton btnCopy, btnShare;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editAllowed = findViewById(R.id.editAllowedExpense);
        editActual = findViewById(R.id.editActualExpense);
        textResult = findViewById(R.id.textExpenseOveruseResult);
        btnCopy = findViewById(R.id.btnCopyExpenseOveruse);
        btnShare = findViewById(R.id.btnShareExpenseOveruse);

        findViewById(R.id.btnCalculateExpenseOveruse)
                .setOnClickListener(v -> calculateExpense());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        findViewById(R.id.btnResetExpenseOveruse)
                .setOnClickListener(v -> reset());
    }

    private void calculateExpense() {
        String allowedStr = editAllowed.getText().toString().trim();
        String actualStr = editActual.getText().toString().trim();

        if (allowedStr.isEmpty() || actualStr.isEmpty()) {
            Toast.makeText(this, "Enter all values", Toast.LENGTH_SHORT).show();
            return;
        }

        double allowed = Double.parseDouble(allowedStr);
        double actual = Double.parseDouble(actualStr);

        if (allowed <= 0 || actual < 0) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
            return;
        }

        double overusedAmount = Math.max(0, actual - allowed);
        double overusePercent = (overusedAmount / allowed) * 100;
        double finalBalance = allowed - actual;

        DecimalFormat df = new DecimalFormat("#.##");

        resultText =
                "Overused amount: " + df.format(overusedAmount) + "\n" +
                        "Overuse %: " + df.format(overusePercent) + "%\n" +
                        "Final balance: " + df.format(finalBalance);

        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(
                ClipData.newPlainText("ExpenseOveruse", resultText));
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(intent, "Share Result"));
    }

    private void reset() {
        editAllowed.setText("");
        editActual.setText("");
        textResult.setText("Expense analysis will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
        resultText = "";
    }
}
