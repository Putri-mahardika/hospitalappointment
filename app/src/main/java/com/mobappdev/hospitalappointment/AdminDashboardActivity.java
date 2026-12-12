package com.mobappdev.hospitalappointment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityAdminDashboardBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity implements AdminAppointmentAdapter.OnAdminAppointmentClickListener {

    private ActivityAdminDashboardBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private AdminAppointmentAdapter adapter;
    private final List<Appointment> allAppointments = new ArrayList<>();
    private final List<Appointment> filteredAppointments = new ArrayList<>();
    private String currentFilter = "Semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupListeners();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void setupListeners() {
        binding.btnLogoutAdmin.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(AdminDashboardActivity.this, "Berhasil keluar dari Admin", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminDashboardActivity.this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            if (checkedId == R.id.chipPending) {
                currentFilter = "Menunggu Verifikasi";
            } else if (checkedId == R.id.chipApproved) {
                currentFilter = "Disetujui";
            } else if (checkedId == R.id.chipRejected) {
                currentFilter = "Ditolak";
            } else if (checkedId == R.id.chipCancelled) {
                currentFilter = "Dibatalkan";
            } else {
                currentFilter = "Semua";
            }
            filterList();
        });
    }

    private void setupRecyclerView() {
        adapter = new AdminAppointmentAdapter(this, filteredAppointments, this);
        binding.rvAdminAppointments.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAdminAppointments.setAdapter(adapter);
    }

    private void loadAppointments() {
        binding.progressBar.setVisibility(View.VISIBLE);

        db.collection("appointments")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.progressBar.setVisibility(View.GONE);
                    allAppointments.clear();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Appointment app = doc.toObject(Appointment.class);
                            if (app != null) {
                                if (app.getAppointmentId() == null || app.getAppointmentId().isEmpty()) {
                                    app.setAppointmentId(doc.getId());
                                }
                                allAppointments.add(app);
                            }
                        }

                        Collections.sort(allAppointments, (a1, a2) -> {
                            if (a1.getCreatedAt() == null && a2.getCreatedAt() == null) return 0;
                            if (a1.getCreatedAt() == null) return 1;
                            if (a2.getCreatedAt() == null) return -1;
                            return a2.getCreatedAt().compareTo(a1.getCreatedAt());
                        });
                    }
                    filterList();
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.tvEmptyAdminList.setVisibility(View.VISIBLE);
                    Toast.makeText(AdminDashboardActivity.this, "Gagal memuat janji temu admin: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterList() {
        filteredAppointments.clear();
        if ("Semua".equalsIgnoreCase(currentFilter)) {
            filteredAppointments.addAll(allAppointments);
        } else {
            for (Appointment app : allAppointments) {
                String status = app.getStatus() != null ? app.getStatus() : "";
                if ("Menunggu Verifikasi".equalsIgnoreCase(currentFilter)) {
                    if ("Menunggu Verifikasi".equalsIgnoreCase(status) || "Terjadwal".equalsIgnoreCase(status)) {
                        filteredAppointments.add(app);
                    }
                } else if (currentFilter.equalsIgnoreCase(status)) {
                    filteredAppointments.add(app);
                }
            }
        }

        if (filteredAppointments.isEmpty()) {
            binding.tvEmptyAdminList.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyAdminList.setVisibility(View.GONE);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(Appointment appointment) {
        openVerifyPage(appointment);
    }

    @Override
    public void onVerifyClick(Appointment appointment) {
        openVerifyPage(appointment);
    }

    private void openVerifyPage(Appointment appointment) {
        if (appointment != null && appointment.getAppointmentId() != null) {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminVerifyActivity.class);
            intent.putExtra("appointmentId", appointment.getAppointmentId());
            startActivity(intent);
        }
    }
}
