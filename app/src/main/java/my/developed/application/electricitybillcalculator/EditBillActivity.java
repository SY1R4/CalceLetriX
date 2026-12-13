package my.developed.application.electricitybillcalculator;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.Locale;

import my.developed.application.electricitybillcalculator.data.Electricity;
import my.developed.application.electricitybillcalculator.model.ElectricityViewModel;

public class EditBillActivity extends AppCompatActivity {

    private ElectricityViewModel electricityViewModel;
    private final String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekRebate;
    private TextView tvRebateDisplay;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;

    private int billId;
    private double calculatedTotalCharges = 0.0;
    private double calculatedFinalCost = 0.0;
    private double calculatedUnitsUsed = 0.0;
    private int calculatedRebatePercent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_bill);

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
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnBack = findViewById(R.id.btnBack);

        // setup month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        // get data passed from history activity
        billId = getIntent().getIntExtra("bill_id", -1);
        String initialMonth = getIntent().getStringExtra("bill_month");
        double initialUnits = getIntent().getDoubleExtra("bill_units", 0.0);
        int initialRebate = getIntent().getIntExtra("bill_rebate", 0);
        calculatedTotalCharges = getIntent().getDoubleExtra("bill_total", 0.0);
        calculatedFinalCost = getIntent().getDoubleExtra("bill_final", 0.0);
        calculatedUnitsUsed = initialUnits;
        calculatedRebatePercent = initialRebate;

        // pre-fill ui with existing record data
        if (initialMonth != null) {
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(initialMonth)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }
        }
        etUnits.setText(initialUnits > 0 ? String.valueOf(initialUnits) : "");
        seekRebate.setProgress(initialRebate);
        tvRebateDisplay.setText(initialRebate + "%");
        tvTotalCharges.setText(String.format(Locale.getDefault(), "RM %.2f", calculatedTotalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", calculatedFinalCost));

        // setup rebate seekbar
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
        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());
        btnBack.setOnClickListener(v -> finish());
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

        calculatedUnitsUsed = units;
        calculatedRebatePercent = rebatePercent;
        calculatedTotalCharges = totalCharges;
        calculatedFinalCost = finalCost;

        tvTotalCharges.setText(String.format(Locale.getDefault(), "RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));
    }

    private void updateRecord() {
        if (calculatedTotalCharges == 0.0 && calculatedFinalCost == 0.0) {
            calculateBill();
            if (calculatedTotalCharges == 0.0 && calculatedFinalCost == 0.0) return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        Electricity bill = new Electricity(month, calculatedUnitsUsed, calculatedRebatePercent, calculatedTotalCharges, calculatedFinalCost);
        bill.setId(billId);

        electricityViewModel.update(bill);
        Toast.makeText(this, "Bill record updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void deleteRecord() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    Electricity bill = new Electricity("", 0, 0, 0, 0);
                    bill.setId(billId);
                    electricityViewModel.delete(bill);
                    Toast.makeText(this, "Record deleted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
