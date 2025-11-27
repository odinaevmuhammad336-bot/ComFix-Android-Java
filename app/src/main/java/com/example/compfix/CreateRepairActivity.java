package com.example.compfix;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class CreateRepairActivity extends AppCompatActivity {

    private RequestRepo repo;
    private boolean isSoft;

    private String selectedDate = "";
    private String selectedTime = "";
    private TextView tvSelectedDateTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_repair);

        repo = new RequestRepo(this);
        isSoft = getIntent().getBooleanExtra("is_soft", false);

        // --- ДОБАВЛЕННАЯ ЧАСТЬ: СТРЕЛКА НАЗАД ---
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Показать стрелку
            if (isSoft) getSupportActionBar().setTitle("Новая заявка (ПО)");
            else getSupportActionBar().setTitle("Новая заявка (Ремонт)");
        }
        // ----------------------------------------

        TextView tvTitle = findViewById(R.id.tvTitle);
        if (isSoft) tvTitle.setText("Заявка на ПО");
        else tvTitle.setText("Заявка на Ремонт");

        EditText etOwner = findViewById(R.id.etOwner);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etModel = findViewById(R.id.etModel);
        EditText etDesc = findViewById(R.id.etDesc);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);

        if(isSoft) etDesc.setHint("Тип ПО (Windows, Office...)");

        // Выбор даты
        findViewById(R.id.btnPickDate).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                selectedDate = String.format("%02d.%02d.%d", dayOfMonth, month + 1, year);
                updateDateTimeDisplay();
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Выбор времени
        findViewById(R.id.btnPickTime).setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                updateDateTimeDisplay();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });

        // Сохранение
        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String owner = etOwner.getText().toString();
            String phone = etPhone.getText().toString();
            String model = etModel.getText().toString();
            String desc = etDesc.getText().toString();

            if (owner.isEmpty() || model.isEmpty() || selectedDate.isEmpty() || selectedTime.isEmpty()) {
                Toast.makeText(this, "Заполните все поля, дату и время!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isSoft) {
                repo.createSoft(owner, phone, model, desc, selectedDate, selectedTime);
            } else {
                repo.createRepair(owner, phone, model, desc, selectedDate, selectedTime);
            }

            Toast.makeText(this, "Заявка успешно создана!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void updateDateTimeDisplay() {
        if (selectedDate.isEmpty() && selectedTime.isEmpty()) return;
        tvSelectedDateTime.setText("Выбрано: " + selectedDate + " в " + selectedTime);
    }

    // --- ДОБАВЛЕННАЯ ЧАСТЬ: ОБРАБОТКА НАЖАТИЯ НА СТРЕЛКУ ---
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Закрывает текущее окно и возвращает назад
        return true;
    }
}