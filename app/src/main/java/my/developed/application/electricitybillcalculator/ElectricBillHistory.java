package my.developed.application.electricitybillcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.List;

import my.developed.application.electricitybillcalculator.adapter.ElectricBillAdapter;
import my.developed.application.electricitybillcalculator.data.Electricity;
import my.developed.application.electricitybillcalculator.model.ElectricityViewModel;

public class ElectricBillHistory extends AppCompatActivity {

    private ListView listViewHistory;
    private ElectricBillAdapter historyAdapter;
    private final List<Electricity> electricityList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.listViewHistory), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listViewHistory = findViewById(R.id.listViewHistory);
        historyAdapter = new ElectricBillAdapter(this, electricityList);
        listViewHistory.setAdapter(historyAdapter);

        ElectricityViewModel electricityViewModel = new ViewModelProvider(this).get(ElectricityViewModel.class);
        electricityViewModel.getAllElectricity().observe(this, list -> {
            if (list != null) {
                electricityList.clear();
                electricityList.addAll(list);
                historyAdapter.notifyDataSetChanged();
            }
        });

        listViewHistory.setOnItemClickListener((parent, view, position, id) -> {
            Electricity item = electricityList.get(position);
            Intent intent = new Intent(ElectricBillHistory.this, EditBillActivity.class);
            intent.putExtra("bill_id", item.getId());
            intent.putExtra("bill_month", item.getMonth());
            intent.putExtra("bill_units", item.getUnitsUsed());
            intent.putExtra("bill_rebate", (int) item.getRebatePercentage());
            intent.putExtra("bill_total", item.getTotalCharges());
            intent.putExtra("bill_final", item.getFinalCost());
            startActivity(intent);
        });
    }
}
