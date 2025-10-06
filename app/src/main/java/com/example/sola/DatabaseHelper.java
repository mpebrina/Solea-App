package com.example.sola;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";//
    private static final String DATABASE_NAME = "SoleaDB";//nama file database
    private static final int DATABASE_VERSION = 1; // versi database

    // Nama Tabel dan Kolom
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_PASSWORD = "password";


    // SQL untuk membuat tabel users
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COL_NAME + " TEXT,"
            + COL_EMAIL + " TEXT UNIQUE," // Email harus unik
            + COL_PHONE + " TEXT,"
            + COL_PASSWORD + " TEXT"
            + ")";

    //konstruktor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        Log.d(TAG, "DatabaseHelper: Konstruktor dipanggil.");
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        Log.d(TAG, "onCreate: Tabel 'users' dibuat.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
        Log.d(TAG, "onUpgrade: Tabel 'users' di-drop dan dibuat ulang.");
    }

    // Metode untuk menambah pengguna baru (dipanggil dari registFragment)
    public boolean addUser(String name, String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_NAME, name);
        contentValues.put(COL_EMAIL, email);
        contentValues.put(COL_PHONE, phone);
        contentValues.put(COL_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, contentValues);
        db.close();
        if (result == -1) {
            Log.e(TAG, "addUser: Gagal menambahkan pengguna baru: " + email);
            return false;
        } else {
            Log.d(TAG, "addUser: Pengguna baru berhasil ditambahkan: " + email);
            return true;
        }
    }

    // Metode untuk mengecek apakah pengguna ada dan password cocok (untuk login)
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_ID};
        String selection = COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int cursorCount = cursor.getCount();
        cursor.close();
        db.close();

        if (cursorCount > 0) {
            Log.d(TAG, "checkUser: Login berhasil untuk email: " + email);
            return true;
        } else {
            Log.d(TAG, "checkUser: Login gagal untuk email: " + email + " (kredensial tidak cocok).");
            return false;
        }
    }

    // Metode untuk mendapatkan data pengguna berdasarkan email (dipanggil dari editprofileFragment)
    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COL_NAME, COL_EMAIL, COL_PHONE};
        String selection = COL_EMAIL + " = ?";
        String[] selectionArgs = {email};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        if (cursor != null) {
            Log.d(TAG, "getUserByEmail: Mencari data untuk email: " + email + ", Ditemukan: " + cursor.getCount() + " baris.");
        } else {
            Log.w(TAG, "getUserByEmail: Cursor null untuk email: " + email);
        }
        return cursor; // Penting: Jangan tutup cursor di sini, biarkan pemanggil yang menutupnya
    }

    // Metode untuk memperbarui data pengguna (dipanggil dari editprofileFragment)
    public boolean updateUser(String oldEmail, String newName, String newPhone, String newEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_NAME, newName);
        contentValues.put(COL_PHONE, newPhone);
        contentValues.put(COL_EMAIL, newEmail); // Perbarui juga email jika berubah

        // Kondisi WHERE clause
        String whereClause = COL_EMAIL + " = ?";
        String[] whereArgs = {oldEmail};

        int rowsAffected = db.update(TABLE_USERS, contentValues, whereClause, whereArgs);
        db.close();

        if (rowsAffected > 0) {
            Log.d(TAG, "updateUser: Pengguna dengan email " + oldEmail + " berhasil diperbarui ke " + newEmail);
            return true;
        } else {
            Log.e(TAG, "updateUser: Gagal memperbarui pengguna dengan email " + oldEmail + " (Tidak ditemukan atau error DB).");
            return false;
        }
    }
}