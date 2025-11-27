package com.example.compfix;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class SelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection);

        // Включаем стрелку "Назад"
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Выбор типа");
        }

        // Кнопка Ремонт Железа
        findViewById(R.id.btnSelectRepair).setOnClickListener(v -> {
            Intent i = new Intent(this, CreateRepairActivity.class);
            i.putExtra("is_soft", false); // Передаем, что это НЕ софт
            startActivity(i);
        });

        // Кнопка Установка ПО
        findViewById(R.id.btnSelectSoft).setOnClickListener(v -> {
            Intent i = new Intent(this, CreateRepairActivity.class);
            i.putExtra("is_soft", true); // Передаем, что это софт
            startActivity(i);
        });
    }

    // Обработка нажатия на стрелку назад
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}