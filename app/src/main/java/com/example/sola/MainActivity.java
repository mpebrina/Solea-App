package com.example.sola;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements LoginFragment.LoginSuccessListener {

    private static final String TAG = "MainActivity";
    private BottomNavigationView bottomNav;
    private String currentLoggedInEmail; // Menyimpan email pengguna yang sedang login

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);

        // Ambil email terakhir yang login dari SharedPreferences saat Activity dibuat
        SharedPreferences sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        currentLoggedInEmail = sharedPref.getString("logged_in_email", null);
        Log.d(TAG, "onCreate: Email tersimpan di SharedPreferences: " + (currentLoggedInEmail != null ? currentLoggedInEmail : "null"));

        // Listener untuk Bottom Navigation
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.homeFragment) {
                selectedFragment = new HomeFragment();
                Log.d(TAG, "BottomNav: HomeFragment dipilih.");
            } else if (itemId == R.id.troliFragment) {
                selectedFragment = new TroliFragment(); // Pastikan kelas ini ada
                Log.d(TAG, "BottomNav: TroliFragment dipilih.");
            } else if (itemId == R.id.historyFragment) {
                selectedFragment = new HistoryFragment(); // Pastikan kelas ini ada
                Log.d(TAG, "BottomNav: HistoryFragment dipilih.");
            } else if (itemId == R.id.edit_profileFragment) {
                selectedFragment = new editprofileFragment(); // Pastikan kelas ini ada

                // Kirim email yang login ke editprofileFragment melalui Bundle
                if (currentLoggedInEmail != null && !currentLoggedInEmail.isEmpty()) {
                    Bundle args = new Bundle();
                    args.putString("user_email", currentLoggedInEmail);
                    selectedFragment.setArguments(args);
                    Log.d(TAG, "BottomNav: Mengirim email '" + currentLoggedInEmail + "' ke editprofileFragment.");
                } else {
                    Log.w(TAG, "BottomNav: currentLoggedInEmail null saat memuat editprofileFragment. Profil mungkin tidak dimuat.");
                    // Opsional: Tampilkan pesan ke pengguna atau arahkan kembali ke Home/Login
                }
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            return true;
        });

        // --- ALUR AWAL APLIKASI: SELALU MULAI DENGAN LOGIN FRAGMENT ---
        // savedInstanceState == null berarti Activity baru saja dibuat
        if (savedInstanceState == null) {
            bottomNav.setVisibility(View.GONE); // Sembunyikan BottomNav di awal
            loadFragment(new LoginFragment()); // Muat LoginFragment sebagai fragment pertama
            Log.d(TAG, "onCreate: Aplikasi pertama kali dijalankan. Memuat LoginFragment.");
        } else {
            // Jika Activity direkonstruksi (misal rotasi layar),
            // sesuaikan visibilitas BottomNav berdasarkan fragment yang sedang aktif
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof LoginFragment || currentFragment instanceof registFragment) {
                // Jika sedang di Login atau Registrasi, BottomNav tetap tersembunyi
                bottomNav.setVisibility(View.GONE);
                Log.d(TAG, "onCreate: Activity direkonstruksi, Login/RegistFragment aktif. BottomNav disembunyikan.");
            } else {
                // Jika di fragment lain (setelah login), BottomNav ditampilkan
                bottomNav.setVisibility(View.VISIBLE);
                Log.d(TAG, "onCreate: Activity direkonstruksi, selain Login/RegistFragment aktif. BottomNav ditampilkan.");
            }
        }
    }

    // Metode pembantu untuk memuat fragment ke dalam FrameLayout
    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        // Penting: Jangan addToBackStack() saat berpindah dari Login ke Home,
        // atau saat klik BottomNav, kecuali Anda ingin tombol back mengulang navigasi.
        // Jika Anda ingin tombol back hanya keluar aplikasi dari Home, atau kembali ke Login dari Registrasi,
        // maka manajemen back stack harus dilakukan secara selektif.
        transaction.commit();
        Log.d(TAG, "loadFragment: Fragment '" + fragment.getClass().getSimpleName() + "' dimuat.");
    }

    // Implementasi dari LoginFragment.LoginSuccessListener (dipanggil dari LoginFragment)
    @Override
    public void onLoginSuccess(String email) {
        Log.d(TAG, "onLoginSuccess: Login berhasil untuk email: " + email);
        this.currentLoggedInEmail = email; // Simpan email yang baru login

        // Setelah login berhasil:
        // 1. Tampilkan Bottom Navigation
        bottomNav.setVisibility(View.VISIBLE);
        Log.d(TAG, "onLoginSuccess: BottomNav sekarang VISIBLE.");

        // 2. Muat HomeFragment
        loadFragment(new HomeFragment());
        Log.d(TAG, "onLoginSuccess: HomeFragment dimuat.");

        // 3. Set HomeFragment sebagai item terpilih di Bottom Navigation
        bottomNav.setSelectedItemId(R.id.homeFragment);
        Log.d(TAG, "onLoginSuccess: HomeFragment disetel sebagai item terpilih di BottomNav.");
    }

    // Menangani tombol kembali pada perangkat
    @Override
    public void onBackPressed() {
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);

        if (currentFragment instanceof LoginFragment || currentFragment instanceof HomeFragment) {
            // Jika di LoginFragment atau HomeFragment, keluar dari aplikasi
            Log.d(TAG, "onBackPressed: Di Login/HomeFragment. Menutup aplikasi.");
            finish();
        } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            // Jika ada fragment di back stack (misal dari registFragment kembali ke LoginFragment)
            Log.d(TAG, "onBackPressed: Pop BackStack. Kembali ke fragment sebelumnya.");
            super.onBackPressed();
        } else {
            // Default behavior jika tidak ada di kondisi di atas (jarang terjadi dengan setup ini)
            Log.d(TAG, "onBackPressed: Tidak ada di back stack, melakukan super.onBackPressed().");
            super.onBackPressed();
        }
    }
}