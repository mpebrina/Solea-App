package com.example.sola;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;


public class LoginFragment extends Fragment {

    private static final String TAG = "LoginFragment";

    private EditText emailInput, passwordInput;
    private Button loginBtn, registerBtn;
    private DatabaseHelper db;

    // Interface untuk berkomunikasi dengan MainActivity
    public interface LoginSuccessListener {
        void onLoginSuccess(String email); // Mengirim email yang berhasil login
    }

    private LoginSuccessListener loginSuccessListener;

    // Pastikan Activity yang menampung fragment ini mengimplementasikan interface LoginSuccessListener
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof LoginSuccessListener) {
            loginSuccessListener = (LoginSuccessListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement LoginSuccessListener");
        }
    }

    public LoginFragment() {
        // Konstruktor kosong wajib untuk fragment
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView: LoginFragment layout di-inflate.");
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d(TAG, "onViewCreated: LoginFragment view siap.");

        emailInput = view.findViewById(R.id.email);
        passwordInput = view.findViewById(R.id.password);
        loginBtn = view.findViewById(R.id.login);
        registerBtn = view.findViewById(R.id.register_btn);
        db = new DatabaseHelper(requireContext());

        // Listener untuk tombol Login
        loginBtn.setOnClickListener(v -> {

            //input user
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            //validasi input
            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(getContext(), "Isi semua field terlebih dahulu", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Login gagal: Email atau password kosong.");
            } else {

                // Pemanggilan ke DatabaseHelper (verifikasi database)
                boolean isValid = db.checkUser(email, password); // Memvalidasi pengguna dengan DatabaseHelper
                if (isValid) {
                    Toast.makeText(getContext(), "Login berhasil", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Login berhasil untuk: " + email);

                    // Simpan email pengguna yang berhasil login ke SharedPreferences
                    SharedPreferences sharedPref = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putString("logged_in_email", email);
                    editor.apply(); // Gunakan apply() untuk asynchronous save

                    // Beri tahu MainActivity bahwa login berhasil, sertakan email
                    if (loginSuccessListener != null) {
                        loginSuccessListener.onLoginSuccess(email);
                    }
                    Log.d(TAG, "Login berhasil. Memberi tahu MainActivity dan menyimpan email.");

                } else {
                    Toast.makeText(getContext(), "Email atau password salah", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Login gagal: Email atau password salah untuk " + email);
                }
            }
        });

        // Listener untuk tombol Register
        registerBtn.setOnClickListener(v -> {
            FragmentTransaction ft = requireActivity().getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_container, new registFragment()); // Ganti ke fragment registrasi
            ft.addToBackStack(null); // Penting: Tambahkan ke back stack agar bisa kembali ke LoginFragment
            ft.commit();
            Log.d(TAG, "Transisi ke RegistFragment dari LoginFragment.");
        });
    }

    @Override
    public void onDetach() {
        super.onDetach();
        loginSuccessListener = null; // Hindari memory leak
    }
}