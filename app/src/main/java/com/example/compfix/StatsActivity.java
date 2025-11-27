package com.example.compfix;

import android.content.ContentValues;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class StatsActivity extends AppCompatActivity {

    private RequestRepo repo;
    private LinearLayout containerRepair, containerSoft;
    private TextView tvCountRepair, tvCountSoft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        // --- ДОБАВЛЕННАЯ ЧАСТЬ: СТРЕЛКА НАЗАД ---
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Статистика");
        }
        // ----------------------------------------

        repo = new RequestRepo(this);
        containerRepair = findViewById(R.id.containerStatsRepair);
        containerSoft = findViewById(R.id.containerStatsSoft);
        tvCountRepair = findViewById(R.id.tvCountRepair);
        tvCountSoft = findViewById(R.id.tvCountSoft);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLists(); // Обновляем каждый раз при возврате (например, после удаления в EditRequest)
    }

    private void loadLists() {
        containerRepair.removeAllViews();
        containerSoft.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        // --- РЕМОНТ ---
        List<ContentValues> repairs = repo.getList("REPAIR");
        tvCountRepair.setText(repairs.size() + " шт.");

        for (ContentValues val : repairs) {
            View view = inflater.inflate(R.layout.item_request, containerRepair, false);
            bindView(view, val);
            containerRepair.addView(view);
        }

        // --- СОФТ ---
        List<ContentValues> softs = repo.getList("SOFT");
        tvCountSoft.setText(softs.size() + " шт.");

        for (ContentValues val : softs) {
            View view = inflater.inflate(R.layout.item_request, containerSoft, false);
            bindView(view, val);
            containerSoft.addView(view);
        }
    }

    private void bindView(View view, ContentValues val) {
        TextView tvModel = view.findViewById(R.id.tvModel);
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvDesc = view.findViewById(R.id.tvDesc);
        TextView tvStatus = view.findViewById(R.id.tvStatus);

        String status = val.getAsString("status");
        String id = val.getAsString("id");

        tvModel.setText(val.getAsString("model"));

        // Дата и время
        String created = val.getAsString("created_date") + " " + val.getAsString("created_time");
        tvDate.setText(created);

        if (val.containsKey("soft_type") && val.getAsString("soft_type") != null) {
            tvDesc.setText("ПО: " + val.getAsString("soft_type"));
        } else {
            tvDesc.setText("Дефект: " + val.getAsString("description"));
        }

        if ("DONE".equals(status)) {
            tvStatus.setText("ВЫПОЛНЕНО");
            tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50")); // Зеленый
            view.setAlpha(0.6f);
        } else {
            tvStatus.setText("В РАБОТЕ");
            tvStatus.setTextColor(android.graphics.Color.parseColor("#FFA000")); // Оранжевый
            view.setAlpha(1.0f);
        }

        // Клик -> Открыть редактор
        view.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(StatsActivity.this, EditRequestActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });
    }

    // --- ДОБАВЛЕННАЯ ЧАСТЬ: РАБОТА СТРЕЛКИ ---
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}