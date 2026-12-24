package com.mobappdev.hospitalappointment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityMainBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String currentUserId = "";
    private String userFullName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        currentUserId = currentUser.getUid();

        setupListeners();
        loadUserProfile();
        loadLatestAppointment();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mAuth.getCurrentUser() != null) {
            loadLatestAppointment();
        }
    }

    private void setupListeners() {
        binding.btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(MainActivity.this, "Berhasil keluar", Toast.LENGTH_SHORT).show();
            navigateToRoleSelection();
        });

        binding.btnAdminDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdminDashboardActivity.class);
            startActivity(intent);
        });

        binding.btnBookAppointment.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BookingFormActivity.class);
            intent.putExtra("userId", currentUserId);
            intent.putExtra("fullName", userFullName);
            startActivity(intent);
        });

        binding.btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            intent.putExtra("userId", currentUserId);
            intent.putExtra("fullName", userFullName);
            startActivity(intent);
        });

        binding.btnHealthCalcBuggy.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HealthCalcBuggyActivity.class);
            startActivity(intent);
        });
    }

    private void loadUserProfile() {
        db.collection("users").document(currentUserId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userFullName = documentSnapshot.getString("fullName");
                        if (userFullName != null && !userFullName.isEmpty()) {
                            binding.tvWelcomeName.setText("Halo, " + userFullName);
                        }
                        String role = documentSnapshot.getString("role");
                        if ("admin".equalsIgnoreCase(role)) {
                            binding.btnAdminDashboard.setVisibility(View.VISIBLE);
                        } else {
                            binding.btnAdminDashboard.setVisibility(View.GONE);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Silently fail or log
                });
    }

    private void loadLatestAppointment() {
        db.collection("appointments")
                .whereEqualTo("userId", currentUserId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        List<Appointment> list = new ArrayList<>();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Appointment app = doc.toObject(Appointment.class);
                            if (app != null && ("Terjadwal".equalsIgnoreCase(app.getStatus()) || "Menunggu Verifikasi".equalsIgnoreCase(app.getStatus()) || "Disetujui".equalsIgnoreCase(app.getStatus()))) {
                                if (app.getAppointmentId() == null || app.getAppointmentId().isEmpty()) {
                                    app.setAppointmentId(doc.getId());
                                }
                                list.add(app);
                            }
                        }

                        if (!list.isEmpty()) {
                            Collections.sort(list, (a1, a2) -> {
                                if (a1.getCreatedAt() == null && a2.getCreatedAt() == null) return 0;
                                if (a1.getCreatedAt() == null) return 1;
                                if (a2.getCreatedAt() == null) return -1;
                                return a2.getCreatedAt().compareTo(a1.getCreatedAt());
                            });

                            Appointment app = list.get(0);
                            binding.layoutAppointmentContent.setVisibility(View.VISIBLE);
                            binding.tvNoAppointmentPlaceholder.setVisibility(View.GONE);

                            binding.tvAppDept.setText(app.getDepartment());
                            binding.tvAppDoctor.setText(app.getDoctorName() != null ? app.getDoctorName() : "");
                            binding.tvAppDateTime.setText(app.getVisitDate() + " | " + app.getTimeSlot());
                            binding.tvAppQueueNum.setText(app.getQueueNumber());
                            binding.tvAppStatus.setText(app.getStatus());
                        } else {
                            showNoAppointment();
                        }
                    } else {
                        showNoAppointment();
                    }
                })
                .addOnFailureListener(e -> showNoAppointment());
    }

    private void showNoAppointment() {
        binding.layoutAppointmentContent.setVisibility(View.GONE);
        binding.tvNoAppointmentPlaceholder.setVisibility(View.VISIBLE);
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToRoleSelection() {
        Intent intent = new Intent(MainActivity.this, RoleSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
