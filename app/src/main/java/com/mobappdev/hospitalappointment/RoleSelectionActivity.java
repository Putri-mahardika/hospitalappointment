package com.mobappdev.hospitalappointment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.mobappdev.hospitalappointment.databinding.ActivityRoleSelectionBinding;
import com.mobappdev.hospitalappointment.databinding.DialogAdminPasswordBinding;

public class RoleSelectionActivity extends AppCompatActivity {

    private ActivityRoleSelectionBinding binding;
    public static final String ADMIN_PASSWORD_SECRET = "admin123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRoleSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.cardPatient.setOnClickListener(v -> openPatientLogin());
        binding.btnPatient.setOnClickListener(v -> openPatientLogin());

        binding.cardAdmin.setOnClickListener(v -> showAdminPasswordDialog());
        binding.btnAdmin.setOnClickListener(v -> showAdminPasswordDialog());
    }

    private void openPatientLogin() {
        Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
        startActivity(intent);
    }

    private void showAdminPasswordDialog() {
        DialogAdminPasswordBinding dialogBinding = DialogAdminPasswordBinding.inflate(LayoutInflater.from(this));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Masuk Admin", null)
                .setNegativeButton("Batal", (dialogInterface, i) -> dialogInterface.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String enteredPassword = dialogBinding.etAdminPassword.getText() != null ?
                    dialogBinding.etAdminPassword.getText().toString().trim() : "";

            dialogBinding.tilAdminPassword.setError(null);

            if (enteredPassword.isEmpty()) {
                dialogBinding.tilAdminPassword.setError("Masukkan kata sandi admin");
                dialogBinding.etAdminPassword.requestFocus();
                return;
            }

            if (ADMIN_PASSWORD_SECRET.equals(enteredPassword)) {
                dialog.dismiss();
                Toast.makeText(RoleSelectionActivity.this, "Login Admin Berhasil!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RoleSelectionActivity.this, AdminDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                dialogBinding.tilAdminPassword.setError("Kata sandi Admin salah! (Gunakan: admin123)");
                dialogBinding.etAdminPassword.requestFocus();
            }
        });
    }
}
