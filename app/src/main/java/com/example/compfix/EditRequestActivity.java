package com.example.compfix;

import android.content.ContentValues;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EditRequestActivity extends AppCompatActivity {

    private RequestRepo repo;
    private String requestId;
    private boolean isSoft = false;

    private EditText etOwner, etPhone, etModel, etDesc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_request);

        // Активируем стрелку назад
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Редактирование");
        }

        repo = new RequestRepo(this);
        requestId = getIntent().getStringExtra("id");

        etOwner = findViewById(R.id.etOwnerEdit);
        etPhone = findViewById(R.id.etPhoneEdit);
        etModel = findViewById(R.id.etModelEdit);
        etDesc = findViewById(R.id.etDescEdit);

        loadData();

        // Кнопка Сохранить
        findViewById(R.id.btnSaveChanges).setOnClickListener(v -> {
            repo.updateRequest(
                    requestId,
                    etOwner.getText().toString(),
                    etPhone.getText().toString(),
                    etModel.getText().toString(),
                    etDesc.getText().toString(),
                    isSoft
            );
            Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Кнопка Выполнено
        findViewById(R.id.btnMarkDone).setOnClickListener(v -> {
            String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
            repo.markDone(requestId, date);
            Toast.makeText(this, "Заявка выполнена!", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Кнопка Удалить
        findViewById(R.id.btnDeleteRequest).setOnClickListener(v -> {
            repo.delete(requestId);
            Toast.makeText(this, "Заявка удалена", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void loadData() {
        ContentValues val = repo.getById(requestId);
        if (val == null) {
            finish();
            return;
        }

        etOwner.setText(val.getAsString("owner"));
        etPhone.setText(val.getAsString("phone"));
        etModel.setText(val.getAsString("model"));

        String type = val.getAsString("type");
        isSoft = "SOFT".equals(type);

        if (isSoft) {
            etDesc.setHint("Тип ПО");
            etDesc.setText(val.getAsString("soft_type"));
        } else {
            etDesc.setHint("Описание проблемы");
            etDesc.setText(val.getAsString("description"));
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}