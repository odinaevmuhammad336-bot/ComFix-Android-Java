package com.example.compfix;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvClock;
    private LinearLayout containerRepair, containerSoft;
    private RequestRepo repo;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repo = new RequestRepo(this);
        tvClock = findViewById(R.id.tvClock);
        containerRepair = findViewById(R.id.containerRepair);
        containerSoft = findViewById(R.id.containerSoft);

        // --- ИЗМЕНЕНИЯ ЗДЕСЬ ---

        // Новая общая кнопка -> Ведет на экран выбора (SelectionActivity)
        findViewById(R.id.btnNewRequest).setOnClickListener(v -> {
            Intent i = new Intent(this, SelectionActivity.class);
            startActivity(i);
        });

        // -----------------------

        findViewById(R.id.btnStats).setOnClickListener(v -> {
            Intent i = new Intent(this, StatsActivity.class);
            startActivity(i);
        });

        startClock();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLists(); // Обновляем списки каждый раз при возврате
    }

    private void loadLists() {
        containerRepair.removeAllViews();
        containerSoft.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        List<ContentValues> repairs = repo.getList("REPAIR");
        for (ContentValues val : repairs) {
            View view = inflater.inflate(R.layout.item_request, containerRepair, false);
            bindView(view, val);
            containerRepair.addView(view);
        }

        List<ContentValues> softs = repo.getList("SOFT");
        for (ContentValues val : softs) {
            View view = inflater.inflate(R.layout.item_request, containerSoft, false);
            bindView(view, val);
            containerSoft.addView(view);
        }
    }

    private void bindView(View view, ContentValues val) {
        TextView tvModel = view.findViewById(R.id.tvModel);
        TextView tvOwner = view.findViewById(R.id.tvOwner);
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvDesc = view.findViewById(R.id.tvDesc);
        TextView tvStatus = view.findViewById(R.id.tvStatus);

        String status = val.getAsString("status");
        String id = val.getAsString("id");

        tvModel.setText(val.getAsString("model"));
        tvOwner.setText(val.getAsString("owner") + " | " + val.getAsString("phone"));
        tvDate.setText(val.getAsString("created_date")); // Только дата для краткости

        // --- ИСПРАВЛЕНИЕ ОШИБКИ NULL ---
        if (val.containsKey("soft_type") && val.getAsString("soft_type") != null) {
            tvDesc.setText("ПО: " + val.getAsString("soft_type"));
        } else {
            tvDesc.setText("Дефект: " + val.getAsString("description"));
        }
        // -------------------------------

        // Цветные статусы
        if ("DONE".equals(status)) {
            tvStatus.setText("ВЫПОЛНЕНО");
            tvStatus.setTextColor(Color.parseColor("#4CAF50")); // Зеленый
        } else {
            tvStatus.setText("В РАБОТЕ");
            tvStatus.setTextColor(Color.parseColor("#FFA000")); // Оранжевый
        }

        // Клик по всей карточке открывает редактор
        view.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditRequestActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });
    }

    private void startClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
                tvClock.setText(time);
                handler.postDelayed(this, 1000);
            }
        });
    }
}