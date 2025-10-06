package com.example.sola;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.provider.MediaStore;


public class editprofileFragment extends Fragment {
    private static final int REQUEST_IMAGE_CAMERA = 2;
    private String emailLoggedIn;
    private static final int REQUEST_IMAGE_PICK = 1;
    private static final int REQUEST_PERMISSIONS = 100;
    private ImageView fotoProfileBtn;
    private EditText profileUser, profileCall, profileEmail;
    private View editName, editPhone, editEmail;
    private DatabaseHelper db;
    public editprofileFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_editprofile, container, false);

        // Inisialisasi view
        fotoProfileBtn = view.findViewById(R.id.foto_profile);
        profileUser = view.findViewById(R.id.profile_user);
        profileCall = view.findViewById(R.id.profile_phone);
        profileEmail = view.findViewById(R.id.profile_email);
        editName = view.findViewById(R.id.edit_name);
        editPhone = view.findViewById(R.id.edit_phone);
        editEmail = view.findViewById(R.id.edit_email);

        db = new DatabaseHelper(requireContext());

        View editFotoBtn = view.findViewById(R.id.edit_foto_profile);
        editFotoBtn.setOnClickListener(v -> {
            String[] options = {"Kamera", "Galeri"};
            new AlertDialog.Builder(requireContext())
                    .setTitle("Pilih Foto")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // Kamera
                            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                                    != PackageManager.PERMISSION_GRANTED) {
                                ActivityCompat.requestPermissions(requireActivity(),
                                        new String[]{Manifest.permission.CAMERA}, REQUEST_IMAGE_CAMERA);
                            } else {
                                openCamera();
                            }
                        } else {
                            // Galeri
                            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                                    != PackageManager.PERMISSION_GRANTED) {
                                ActivityCompat.requestPermissions(requireActivity(),
                                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSIONS);
                            } else {
                                openImagePicker();
                            }
                        }
                    }).show();
        });


        // Nonaktifkan input saat awal
        profileUser.setEnabled(false);
        profileCall.setEnabled(false);
        profileEmail.setEnabled(false);

        // Ambil email login
        if (getArguments() != null) {
            emailLoggedIn = getArguments().getString("user_email");
        }

        // Ambil data dari database
        Cursor cursor = db.getUserByEmail(emailLoggedIn);
        if (cursor != null && cursor.moveToFirst()) {
            profileUser.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
            profileCall.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE)));
            profileEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMAIL)));
            cursor.close();
        }

        // Buka galeri
        fotoProfileBtn.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA},
                        REQUEST_PERMISSIONS);
            } else {
                openImagePicker();
            }
        });

        // Aktifkan edit dan fokus
        editName.setOnClickListener(v -> {
            profileUser.setEnabled(true);
            profileUser.requestFocus();
        });

        editPhone.setOnClickListener(v -> {
            profileCall.setEnabled(true);
            profileCall.requestFocus();
        });

        editEmail.setOnClickListener(v -> {
            profileEmail.setEnabled(true);
            profileEmail.requestFocus();
        });

        // Simpan saat fokus berubah
        profileUser.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) saveChanges();
        });

        profileCall.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) saveChanges();
        });

        profileEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) saveChanges();
        });

        // Klik sembarang tempat akan menyimpan
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                saveChanges();
                return false;
            }
            return false;
        });

        return view;
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivityForResult(cameraIntent, REQUEST_IMAGE_CAMERA);
        }
    }

    private void saveChanges() {
        String newName = profileUser.getText().toString().trim();
        String newPhone = profileCall.getText().toString().trim();
        String newEmail = profileEmail.getText().toString().trim();

        if (TextUtils.isEmpty(newName) || TextUtils.isEmpty(newPhone) || TextUtils.isEmpty(newEmail)) {
            Toast.makeText(getContext(), "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validasi email
        if (!(newEmail.endsWith("@gmail.com") || newEmail.endsWith("@gmail.co.id"))) {
            Toast.makeText(getContext(), "Gunakan email @gmail.com atau @gmail.co.id", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean updated = db.updateUser(emailLoggedIn, newName, newPhone, newEmail);
        if (updated) {
            Toast.makeText(getContext(), "Profil diperbarui", Toast.LENGTH_SHORT).show();
            emailLoggedIn = newEmail; // perbarui email utama
        } else {
            Toast.makeText(getContext(), "Gagal memperbarui profil", Toast.LENGTH_SHORT).show();
        }

        profileUser.setEnabled(false);
        profileCall.setEnabled(false);
        profileEmail.setEnabled(false);
    }

    private void openImagePicker() {
        Intent pickPhoto = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(pickPhoto, REQUEST_IMAGE_PICK);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == REQUEST_IMAGE_PICK) {
                Uri selectedImage = data.getData();
                fotoProfileBtn.setImageURI(selectedImage);
            } else if (requestCode == REQUEST_IMAGE_CAMERA) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                fotoProfileBtn.setImageBitmap(photo);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openImagePicker();
        } else if (requestCode == REQUEST_IMAGE_CAMERA && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        }
    }
}
