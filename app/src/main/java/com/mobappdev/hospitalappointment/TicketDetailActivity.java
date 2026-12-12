package com.mobappdev.hospitalappointment;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityTicketDetailBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

public class TicketDetailActivity extends AppCompatActivity {

    private ActivityTicketDetailBinding binding;
    private FirebaseFirestore db;
    private String appointmentId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        if (getIntent() != null) {
            appointmentId = getIntent().getStringExtra("appointmentId");
        }

        if (appointmentId != null && !appointmentId.isEmpty()) {
            loadTicketDetail(appointmentId);
        } else {
            Toast.makeText(this, "ID Janji temu tidak ditemukan", Toast.LENGTH_SHORT).show();
        }

        binding.btnGoHistory.setOnClickListener(v -> {
            Intent intent = new Intent(TicketDetailActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        binding.btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(TicketDetailActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void loadTicketDetail(String id) {
        db.collection("appointments").document(id)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Appointment appointment = documentSnapshot.toObject(Appointment.class);
                        if (appointment != null) {
                            binding.tvQueueNumber.setText(appointment.getQueueNumber());

                            String status = appointment.getStatus() != null ? appointment.getStatus() : "Menunggu Verifikasi";
                            binding.tvStatus.setText(status);

                            if ("Disetujui".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_approved_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_approved_text));
                                binding.layoutRejectionReason.setVisibility(View.GONE);
                            } else if ("Ditolak".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_rejected_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_rejected_text));
                                if (appointment.getRejectionReason() != null && !appointment.getRejectionReason().isEmpty()) {
                                    binding.tvRejectionReason.setText(appointment.getRejectionReason());
                                    binding.layoutRejectionReason.setVisibility(View.VISIBLE);
                                } else {
                                    binding.layoutRejectionReason.setVisibility(View.GONE);
                                }
                            } else if ("Dibatalkan".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_cancelled_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_cancelled_text));
                                binding.layoutRejectionReason.setVisibility(View.GONE);
                            } else if ("Selesai".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_completed_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_completed_text));
                                binding.layoutRejectionReason.setVisibility(View.GONE);
                            } else {
                                // Menunggu Verifikasi / Terjadwal
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_pending_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_pending_text));
                                binding.layoutRejectionReason.setVisibility(View.GONE);
                            }

                            binding.tvPatientName.setText(appointment.getPatientName());
                            binding.tvDeptAndDoctor.setText(appointment.getDepartment() + " - " + (appointment.getDoctorName() != null ? appointment.getDoctorName() : ""));
                            binding.tvDateTime.setText(appointment.getVisitDate() + " | " + appointment.getTimeSlot());
                            binding.tvVisitType.setText(appointment.getVisitType());
                            binding.tvComplaint.setText(appointment.getComplaint());
                        }
                    } else {
                        Toast.makeText(TicketDetailActivity.this, "Data tiket tidak ditemukan", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(TicketDetailActivity.this, "Gagal memuat tiket: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
