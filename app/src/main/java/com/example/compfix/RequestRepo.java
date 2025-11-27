package com.example.compfix;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RequestRepo {
    private final DbHelper helper;

    public RequestRepo(Context c) {
        helper = new DbHelper(c);
    }

    // Добавить ремонт железа
    public void createRepair(String owner, String phone, String model, String desc, String date, String time) {
        ContentValues v = new ContentValues();
        v.put("id", UUID.randomUUID().toString());
        v.put("owner", owner);
        v.put("phone", phone);
        v.put("model", model);
        v.put("description", desc);
        v.put("type", "REPAIR");
        v.put("status", "IN_PROGRESS");
        v.put("created_date", date);
        v.put("created_time", time);
        getDb().insert(DbHelper.T_REQUESTS, null, v);
    }

    // Добавить установку ПО
    public void createSoft(String owner, String phone, String model, String softType, String date, String time) {
        ContentValues v = new ContentValues();
        v.put("id", UUID.randomUUID().toString());
        v.put("owner", owner);
        v.put("phone", phone);
        v.put("model", model);
        v.put("soft_type", softType);
        v.put("type", "SOFT");
        v.put("status", "IN_PROGRESS");
        v.put("created_date", date);
        v.put("created_time", time);
        getDb().insert(DbHelper.T_REQUESTS, null, v);
    }

    // Получить список по типу (REPAIR или SOFT)
    public List<ContentValues> getList(String type) {
        List<ContentValues> list = new ArrayList<>();
        Cursor c = getDb().query(DbHelper.T_REQUESTS, null, "type=?", new String[]{type}, null, null, "created_date DESC");

        while (c.moveToNext()) {
            ContentValues v = new ContentValues();

            // --- ИСПРАВЛЕНИЕ ЗДЕСЬ ---
            // Мы используем стандартные средства Android, без сторонних библиотек:
            for (String col : c.getColumnNames()) {
                v.put(col, c.getString(c.getColumnIndexOrThrow(col)));
            }
            // -------------------------

            list.add(v);
        }
        c.close();
        return list;
    }
    // Получить одну запись по ID
    public ContentValues getById(String id) {
        Cursor c = getDb().query(DbHelper.T_REQUESTS, null, "id=?", new String[]{id}, null, null, null);
        if (c != null && c.moveToFirst()) {
            ContentValues v = new ContentValues();
            for (String col : c.getColumnNames()) {
                v.put(col, c.getString(c.getColumnIndexOrThrow(col)));
            }
            c.close();
            return v;
        }
        return null;
    }

    // Обновить данные (тексты)
    public void updateRequest(String id, String owner, String phone, String model, String descOrSoftType, boolean isSoft) {
        ContentValues v = new ContentValues();
        v.put("owner", owner);
        v.put("phone", phone);
        v.put("model", model);

        if (isSoft) {
            v.put("soft_type", descOrSoftType);
        } else {
            v.put("description", descOrSoftType);
        }

        getDb().update(DbHelper.T_REQUESTS, v, "id=?", new String[]{id});
    }
    // Удалить
    public void delete(String id) {
        getDb().delete(DbHelper.T_REQUESTS, "id=?", new String[]{id});
    }

    // Отметить выполненным
    public void markDone(String id, String date) {
        ContentValues v = new ContentValues();
        v.put("status", "DONE");
        v.put("done_date", date);
        getDb().update(DbHelper.T_REQUESTS, v, "id=?", new String[]{id});
    }

    // Статистика
    public int count(String type, String status) {
        String sel = "type=? AND status=?";
        Cursor c = getDb().rawQuery("SELECT COUNT(*) FROM " + DbHelper.T_REQUESTS + " WHERE " + sel, new String[]{type, status});
        c.moveToFirst();
        int res = c.getInt(0);
        c.close();
        return res;
    }

    private SQLiteDatabase getDb() {
        return helper.getWritableDatabase();
    }
}
