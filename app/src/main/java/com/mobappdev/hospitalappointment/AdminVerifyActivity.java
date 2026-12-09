package com.mobappdev.hospitalappointment;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityAdminVerifyBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

public class AdminVerifyActivity extends AppCompatActivity {

    private ActivityAdminVerifyBinding binding;
    private FirebaseFirestore db;
    private String appointmentId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminVerifyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        if (getIntent() != null) {
            appointmentId = getIntent().getStringExtra("appointmentId");
        }

        if (appointmentId != null && !appointmentId.isEmpty()) {
            loadDetail(appointmentId);
        } else {
            Toast.makeText(this, "ID Janji temu tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.btnApprove.setOnClickListener(v -> updateAppointmentStatus("Disetujui"));
        binding.btnReject.setOnClickListener(v -> updateAppointmentStatus("Ditolak"));
    }

    private void loadDetail(String id) {
        setLoading(true);
        db.collection("appointments").document(id)
                .get()
                .addOnSuccessListener(doc -> {
                    setLoading(false);
                    if (doc.exists()) {
                        Appointment appointment = doc.toObject(Appointment.class);
                        if (appointment != null) {
                            binding.tvQueueNumber.setText(appointment.getQueueNumber());

                            String status = appointment.getStatus() != null ? appointment.getStatus() : "Menunggu Verifikasi";
                            binding.tvStatus.setText(status);

                            if ("Disetujui".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_approved_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_approved_text));
                            } else if ("Ditolak".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_rejected_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_rejected_text));
                            } else if ("Dibatalkan".equalsIgnoreCase(status)) {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_cancelled_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_cancelled_text));
                            } else {
                                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_pending_bg)));
                                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_pending_text));
                            }

                            binding.tvPatientName.setText(appointment.getPatientName());
                            binding.tvPhone.setText(appointment.getPhone() != null ? appointment.getPhone() : "-");
                            binding.tvDeptAndDoctor.setText(appointment.getDepartment() + " - " + (appointment.getDoctorName() != null ? appointment.getDoctorName() : ""));
                            binding.tvDateTime.setText(appointment.getVisitDate() + " | " + appointment.getTimeSlot());
                            binding.tvVisitType.setText(appointment.getVisitType());
                            binding.tvComplaint.setText(appointment.getComplaint());
                        }
                    } else {
                        Toast.makeText(AdminVerifyActivity.this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Gagal memuat detail: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateAppointmentStatus(String newStatus) {
        setLoading(true);
        db.collection("appointments").document(appointmentId)
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Janji temu telah diubah menjadi: " + newStatus, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Gagal memproses verifikasi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnApprove.setEnabled(!isLoading);
        binding.btnReject.setEnabled(!isLoading);
    }
}
