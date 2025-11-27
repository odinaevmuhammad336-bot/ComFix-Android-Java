package com.example.compfix;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "compfix.db";
    public static final int DB_VER = 1;
    public static final String T_REQUESTS = "requests";

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VER);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создаем таблицу.
        // type: REPAIR (ремонт) или SOFT (ПО)
        // status: IN_PROGRESS или DONE
        String sql = "CREATE TABLE " + T_REQUESTS + " (" +
                "id TEXT PRIMARY KEY, " +
                "owner TEXT, " +
                "phone TEXT, " +
                "model TEXT, " +
                "description TEXT, " + // Для ремонта
                "soft_type TEXT, " +   // Для ПО (вместо цвета)
                "type TEXT, " +
                "status TEXT, " +
                "created_date TEXT, " +
                "created_time TEXT, " +
                "done_date TEXT" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + T_REQUESTS);
        onCreate(db);
    }
}
