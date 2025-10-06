package com.example.sola;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Log; // Penting untuk debugging

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.button.MaterialButton; // Untuk login_btn (MaterialButton)

public class registFragment extends Fragment {

    private static final String TAG = "RegistFragment"; // Tag untuk Logcat

    // Mengubah nama variabel agar sesuai dengan ID di XML Anda
    private EditText nameInput, phoneInput, emailInput, passwordInput;
    private Button registerButton; // Ini adalah Button untuk register
    private MaterialButton loginButton; // Ini adalah MaterialButton untuk login_btn

    private DatabaseHelper db;

    public registFragment() {
        // Required empty public constructor
        Log.d(TAG, "RegistFragment: Konstruktor dipanggil.");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: RegistFragment layout di-inflate.");
        return inflater.inflate(R.layout.fragment_regist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: RegistFragment view siap.");

        // Inisialisasi EditText sesuai dengan ID baru dari XML
        nameInput = view.findViewById(R.id.fullname); // ID berubah dari 'name' menjadi 'fullname'
        phoneInput = view.findViewById(R.id.phone);   // ID berubah dari 'phone_num' menjadi 'phone'
        emailInput = view.findViewById(R.id.email);   // ID berubah dari 'email_reg' menjadi 'email'
        passwordInput = view.findViewById(R.id.password); // ID berubah dari 'password_reg' menjadi 'password'

        // Inisialisasi Button Register
        registerButton = view.findViewById(R.id.register); // ID berubah dari 'register_btn_reg' menjadi 'register'

        // Inisialisasi MaterialButton Login
        loginButton = view.findViewById(R.id.login_btn); // ID baru untuk tombol login

        // Inisialisasi DatabaseHelper
        db = new DatabaseHelper(requireContext());

        // Listener untuk tombol Register
        registerButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String phoneNum = phoneInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String pass = passwordInput.getText().toString().trim();

            Log.d(TAG, "Register Button Clicked. Name: " + name + ", Phone: " + phoneNum + ", Email: " + email);

            // Validasi input
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phoneNum) || TextUtils.isEmpty(email) ||
                    TextUtils.isEmpty(pass)) {
                Toast.makeText(getContext(), "Isi semua field terlebih dahulu", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Registrasi gagal: Ada field kosong.");
                return;
            }

            // Validasi format email (opsional, tapi disarankan)
            if (!(email.endsWith("@gmail.com") || email.endsWith("@gmail.co.id"))) {
                Toast.makeText(getContext(), "Gunakan email @gmail.com atau @gmail.co.id", Toast.LENGTH_SHORT).show();
                Log.w(TAG, "Registrasi gagal: Format email tidak valid.");
                return;
            }

            // Cek apakah email sudah terdaftar
            Cursor checkEmailCursor = null;
            try {
                SQLiteDatabase readableDb = db.getReadableDatabase();
                checkEmailCursor = readableDb.query(DatabaseHelper.TABLE_USERS,
                        new String[]{DatabaseHelper.COL_EMAIL},
                        DatabaseHelper.COL_EMAIL + " = ?",
                        new String[]{email},
                        null, null, null);

                if (checkEmailCursor != null && checkEmailCursor.getCount() > 0) {
                    Toast.makeText(getContext(), "Email sudah terdaftar", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Registrasi gagal: Email sudah terdaftar: " + email);
                    return;
                }
            } finally {
                if (checkEmailCursor != null) {
                    checkEmailCursor.close();
                }
            }

            // Panggil metode addUser dari DatabaseHelper
            boolean inserted = db.addUser(name, email, phoneNum, pass);
            Log.d(TAG, "addUser method called. Result: " + inserted);

            if (inserted) {
                Toast.makeText(getContext(), "Registrasi berhasil", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Registrasi berhasil untuk: " + email);

                // Setelah registrasi berhasil, kembali ke LoginFragment
                // Ini akan mem-pop registFragment dari back stack, kembali ke LoginFragment
                if (getFragmentManager() != null) {
                    getFragmentManager().popBackStack();
                    Log.d(TAG, "Kembali ke LoginFragment setelah registrasi berhasil.");
                }
            } else {
                Toast.makeText(getContext(), "Registrasi gagal. Coba lagi.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Registrasi gagal di database untuk: " + email);
            }
        });

        // Listener untuk tombol Login (dari registrasi kembali ke login)
        loginButton.setOnClickListener(v -> {
            // Kembali ke LoginFragment. Karena LoginFragment ditambahkan ke back stack
            // saat berpindah dari LoginFragment ke registFragment, cukup panggil popBackStack().
            if (getFragmentManager() != null) {
                getFragmentManager().popBackStack();
                Log.d(TAG, "Login button clicked: Popping back stack to LoginFragment.");
            }
        });
    }
}