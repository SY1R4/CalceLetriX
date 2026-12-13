package my.developed.application.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;

import my.developed.application.electricitybillcalculator.data.Electricity;
import my.developed.application.electricitybillcalculator.model.ElectricityViewModel;
import my.developed.application.electricitybillcalculator.ElectricBillHistory;

public class MainActivity extends AppCompatActivity {

    private ElectricityViewModel electricityViewModel;
    private final String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekRebate;
    private TextView tvRebateDisplay;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;

    private double calculatedTotalCharges = 0.0;
    private double calculatedFinalCost = 0.0;
    private double calculatedUnitsUsed = 0.0;
    private int calculatedRebatePercent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        electricityViewModel = new ViewModelProvider(this).get(ElectricityViewModel.class);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // initialize views
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebateDisplay = findViewById(R.id.tvRebateDisplay);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnViewList = findViewById(R.id.btnViewList);
        Button btnGoAbout = findViewById(R.id.btnGoAbout);

        // setup month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        // setup rebate seekbar listener
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateDisplay.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculateBill());
        btnClear.setOnClickListener(v -> clearFields());
        btnSave.setOnClickListener(v -> saveRecord());
        btnGoAbout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, activity_about.class)));
        btnViewList.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ElectricBillHistory.class)));
    }

    private void calculateBill() {
        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter electricity units used");
            etUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            Toast.makeText(this, "Units must be between 1 and 1000 kWh", Toast.LENGTH_SHORT).show();
            return;
        }

        int rebatePercent = seekRebate.getProgress();

        // calculate total charges based on tiered block rates
        double totalCharges = 0.0;
        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }

        double rebateAmount = totalCharges * (rebatePercent / 100.0);
        double finalCost = totalCharges - rebateAmount;

        // store values for saving
        calculatedUnitsUsed = units;
        calculatedRebatePercent = rebatePercent;
        calculatedTotalCharges = totalCharges;
        calculatedFinalCost = finalCost;

        // display output results
        tvTotalCharges.setText(String.format(Locale.getDefault(), "RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));
    }

    private void saveRecord() {
        if (calculatedTotalCharges == 0.0 && calculatedFinalCost == 0.0) {
            calculateBill();
            if (calculatedTotalCharges == 0.0 && calculatedFinalCost == 0.0) return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        Electricity bill = new Electricity(month, calculatedUnitsUsed, calculatedRebatePercent, calculatedTotalCharges, calculatedFinalCost);

        electricityViewModel.insert(bill);
        Toast.makeText(this, "Bill record saved successfully!", Toast.LENGTH_SHORT).show();
    }

    private void clearFields() {
        etUnits.setText("");
        seekRebate.setProgress(0);
        tvRebateDisplay.setText("0%s");
        spinnerMonth.setSelection(0);
        tvTotalCharges.setText("RM 0.00");
        tvFinalCost.setText("RM 0.00");
        calculatedTotalCharges = 0.0;
        calculatedFinalCost = 0.0;
        calculatedUnitsUsed = 0.0;
        calculatedRebatePercent = 0;
    }
}
