package com.mobappdev.hospitalappointment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityHistoryBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryActivity extends AppCompatActivity implements AppointmentAdapter.OnAppointmentClickListener {

    private ActivityHistoryBinding binding;
    private FirebaseFirestore db;
    private AppointmentAdapter adapter;
    private final List<Appointment> appointmentList = new ArrayList<>();
    private String userId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        if (getIntent() != null) {
            userId = getIntent().getStringExtra("userId");
        }

        if (userId == null || userId.isEmpty()) {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                userId = currentUser.getUid();
            }
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();

        if (userId != null && !userId.isEmpty()) {
            loadHistory();
        } else {
            binding.tvEmptyHistory.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userId != null && !userId.isEmpty()) {
            loadHistory();
        }
    }

    private void setupRecyclerView() {
        adapter = new AppointmentAdapter(this, appointmentList, this);
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(adapter);
    }

    private void loadHistory() {
        binding.progressBar.setVisibility(View.VISIBLE);

        db.collection("appointments")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.progressBar.setVisibility(View.GONE);
                    appointmentList.clear();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Appointment app = doc.toObject(Appointment.class);
                            if (app != null) {
                                if (app.getAppointmentId() == null || app.getAppointmentId().isEmpty()) {
                                    app.setAppointmentId(doc.getId());
                                }
                                appointmentList.add(app);
                            }
                        }

                        Collections.sort(appointmentList, (a1, a2) -> {
                            if (a1.getCreatedAt() == null && a2.getCreatedAt() == null) return 0;
                            if (a1.getCreatedAt() == null) return 1;
                            if (a2.getCreatedAt() == null) return -1;
                            return a2.getCreatedAt().compareTo(a1.getCreatedAt());
                        });
                    }

                    if (!appointmentList.isEmpty()) {
                        binding.tvEmptyHistory.setVisibility(View.GONE);
                    } else {
                        binding.tvEmptyHistory.setVisibility(View.VISIBLE);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.tvEmptyHistory.setVisibility(View.VISIBLE);
                    Toast.makeText(HistoryActivity.this, "Gagal memuat riwayat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onItemClick(Appointment appointment) {
        if (appointment != null && appointment.getAppointmentId() != null) {
            Intent intent = new Intent(HistoryActivity.this, TicketDetailActivity.class);
            intent.putExtra("appointmentId", appointment.getAppointmentId());
            startActivity(intent);
        }
    }

    @Override
    public void onCancelClick(Appointment appointment, int position) {
        if (appointment == null || appointment.getAppointmentId() == null) return;

        db.collection("appointments")
                .document(appointment.getAppointmentId())
                .update("status", "Dibatalkan")
                .addOnSuccessListener(aVoid -> {
                    appointment.setStatus("Dibatalkan");
                    if (position >= 0 && position < appointmentList.size()) {
                        appointmentList.set(position, appointment);
                        adapter.notifyItemChanged(position);
                    }
                    Toast.makeText(HistoryActivity.this, "Janji temu berhasil dibatalkan", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(HistoryActivity.this, "Gagal membatalkan janji temu: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
