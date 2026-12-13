package my.developed.application.electricitybillcalculator.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

import my.developed.application.electricitybillcalculator.R;
import my.developed.application.electricitybillcalculator.data.Electricity;

public class ElectricBillAdapter extends BaseAdapter {
    private final Context context;
    private final List<Electricity> items;

    public ElectricBillAdapter(Context context, List<Electricity> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_bill, parent, false);
        }

        Electricity item = items.get(position);

        TextView tvMonth = convertView.findViewById(R.id.tvListMonth);
        TextView tvFinalCost = convertView.findViewById(R.id.tvListFinalCost);

        tvMonth.setText("Month: " + item.getMonth());
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", item.getFinalCost()));

        return convertView;
    }
}
