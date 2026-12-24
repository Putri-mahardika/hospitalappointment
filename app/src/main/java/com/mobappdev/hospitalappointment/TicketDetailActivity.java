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
                            binding.tvQueueNumber.setText(displayValue(appointment.getQueueNumber(), "-"));

                            String status = displayValue(appointment.getStatus(), "Menunggu Verifikasi");
                            binding.tvStatus.setText(status);

                            showStatus(status, appointment.getRejectionReason());

                            binding.tvPatientName.setText(displayValue(appointment.getPatientName(), "-"));
                            binding.tvDeptAndDoctor.setText(displayValue(appointment.getDepartment(), "-")
                                    + " - " + displayValue(appointment.getDoctorName(), "-"));
                            binding.tvDateTime.setText(displayValue(appointment.getVisitDate(), "-")
                                    + " | " + displayValue(appointment.getTimeSlot(), "-"));
                            binding.tvVisitType.setText(displayValue(appointment.getVisitType(), "-"));
                            binding.tvComplaint.setText(displayValue(appointment.getComplaint(), "-"));
                        } else {
                            Toast.makeText(TicketDetailActivity.this, "Data tiket tidak dapat dibaca", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(TicketDetailActivity.this, "Data tiket tidak ditemukan", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(TicketDetailActivity.this, "Gagal memuat tiket: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showStatus(String status, String rejectionReason) {
        int backgroundColor = R.color.status_pending_bg;
        int textColor = R.color.status_pending_text;

        if ("Disetujui".equalsIgnoreCase(status)) {
            backgroundColor = R.color.status_approved_bg;
            textColor = R.color.status_approved_text;
        } else if ("Ditolak".equalsIgnoreCase(status)) {
            backgroundColor = R.color.status_rejected_bg;
            textColor = R.color.status_rejected_text;
        } else if ("Dibatalkan".equalsIgnoreCase(status)) {
            backgroundColor = R.color.status_cancelled_bg;
            textColor = R.color.status_cancelled_text;
        } else if ("Selesai".equalsIgnoreCase(status)) {
            backgroundColor = R.color.status_completed_bg;
            textColor = R.color.status_completed_text;
        }

        binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, backgroundColor)));
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, textColor));

        if ("Ditolak".equalsIgnoreCase(status) && rejectionReason != null && !rejectionReason.trim().isEmpty()) {
            binding.tvRejectionReason.setText(rejectionReason.trim());
            binding.layoutRejectionReason.setVisibility(View.VISIBLE);
        } else {
            binding.layoutRejectionReason.setVisibility(View.GONE);
        }
    }

    private String displayValue(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }
}
