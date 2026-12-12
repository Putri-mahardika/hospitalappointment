package com.mobappdev.hospitalappointment;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityAdminVerifyBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

import java.util.HashMap;
import java.util.Map;

public class AdminVerifyActivity extends AppCompatActivity {

    private ActivityAdminVerifyBinding binding;
    private FirebaseFirestore db;
    private String appointmentId = "";
    private Appointment currentAppointment;

    private final String[] doctors = {
            "Dr. Andi Wijaya, Sp.PD",
            "Dr. Sarah Maya, Sp.KG",
            "Dr. Budi Santoso, Sp.A",
            "Dr. Hendra Kusuma, Sp.PD"
    };

    private final String[] timeSlots = {
            "08:00 - 10:00",
            "10:00 - 12:00",
            "13:00 - 15:00"
    };

    private boolean isConflict = false;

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
            setupDropdowns();
            loadDetail(appointmentId);
        } else {
            Toast.makeText(this, "ID Janji temu tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.btnApprove.setOnClickListener(v -> approveAppointment());
        binding.btnReject.setOnClickListener(v -> rejectAppointment());
    }

    private void setupDropdowns() {
        ArrayAdapter<String> doctorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, doctors);
        binding.actvDoctor.setAdapter(doctorAdapter);

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, timeSlots);
        binding.actvTimeSlot.setAdapter(timeAdapter);

        binding.actvDoctor.setOnItemClickListener((parent, view, position, id) -> checkDoctorAvailability());
        binding.actvTimeSlot.setOnItemClickListener((parent, view, position, id) -> checkDoctorAvailability());
    }

    private void loadDetail(String id) {
        setLoading(true);
        db.collection("appointments").document(id)
                .get()
                .addOnSuccessListener(doc -> {
                    setLoading(false);
                    if (doc.exists()) {
                        currentAppointment = doc.toObject(Appointment.class);
                        if (currentAppointment != null) {
                            if (currentAppointment.getAppointmentId() == null || currentAppointment.getAppointmentId().isEmpty()) {
                                currentAppointment.setAppointmentId(doc.getId());
                            }
                            displayAppointmentDetail(currentAppointment);
                            checkDoctorAvailability();
                        }
                    } else {
                        Toast.makeText(AdminVerifyActivity.this, "Data janji temu tidak ditemukan", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Gagal memuat detail: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void displayAppointmentDetail(Appointment app) {
        binding.tvQueueNumber.setText(app.getQueueNumber());

        String status = app.getStatus() != null ? app.getStatus() : "Menunggu Verifikasi";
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

        binding.tvPatientName.setText(app.getPatientName());
        binding.tvPhone.setText(app.getPhone() != null ? app.getPhone() : "-");
        binding.tvVisitDate.setText(app.getVisitDate());
        binding.tvVisitType.setText(app.getVisitType());
        binding.tvComplaint.setText(app.getComplaint());

        if (app.getDoctorName() != null && !app.getDoctorName().isEmpty()) {
            binding.actvDoctor.setText(app.getDoctorName(), false);
        } else {
            binding.actvDoctor.setText(doctors[0], false);
        }

        if (app.getTimeSlot() != null && !app.getTimeSlot().isEmpty()) {
            binding.actvTimeSlot.setText(app.getTimeSlot(), false);
        } else {
            binding.actvTimeSlot.setText(timeSlots[0], false);
        }

        if (app.getRejectionReason() != null && !app.getRejectionReason().isEmpty()) {
            binding.etRejectionReason.setText(app.getRejectionReason());
        }
    }

    private void checkDoctorAvailability() {
        if (currentAppointment == null) return;

        String selectedDoctor = binding.actvDoctor.getText() != null ? binding.actvDoctor.getText().toString().trim() : "";
        String selectedTimeSlot = binding.actvTimeSlot.getText() != null ? binding.actvTimeSlot.getText().toString().trim() : "";
        String visitDate = currentAppointment.getVisitDate() != null ? currentAppointment.getVisitDate() : "";

        if (selectedDoctor.isEmpty() || selectedTimeSlot.isEmpty() || visitDate.isEmpty()) return;

        db.collection("appointments")
                .whereEqualTo("doctorName", selectedDoctor)
                .whereEqualTo("visitDate", visitDate)
                .whereEqualTo("timeSlot", selectedTimeSlot)
                .get()
                .addOnSuccessListener(querySnapshots -> {
                    boolean foundConflict = false;
                    String conflictInfo = "";

                    if (!querySnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : querySnapshots.getDocuments()) {
                            String docId = doc.getId();
                            if (!docId.equalsIgnoreCase(appointmentId)) {
                                String status = doc.getString("status");
                                if ("Disetujui".equalsIgnoreCase(status) || "Terjadwal".equalsIgnoreCase(status)) {
                                    foundConflict = true;
                                    String queueNum = doc.getString("queueNumber");
                                    String patient = doc.getString("patientName");
                                    conflictInfo = "Antrean " + (queueNum != null ? queueNum : "") + " (" + (patient != null ? patient : "Pasien") + ")";
                                    break;
                                }
                            }
                        }
                    }

                    // Check optional doctor_schedules collection if present
                    if (!foundConflict) {
                        checkDoctorSchedulesCollection(selectedDoctor, visitDate, selectedTimeSlot);
                    } else {
                        showConflictStatus(conflictInfo, selectedDoctor, selectedTimeSlot);
                    }
                })
                .addOnFailureListener(e -> showAvailableStatus());
    }

    private void checkDoctorSchedulesCollection(String doctor, String date, String timeSlot) {
        db.collection("doctor_schedules")
                .whereEqualTo("doctorName", doctor)
                .whereEqualTo("visitDate", date)
                .whereEqualTo("timeSlot", timeSlot)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                        Boolean available = doc.getBoolean("isAvailable");
                        if (available != null && !available) {
                            showConflictStatus("Jadwal dokter tidak tersedia pada jam tersebut", doctor, timeSlot);
                            return;
                        }
                    }
                    showAvailableStatus();
                })
                .addOnFailureListener(e -> showAvailableStatus());
    }

    private void showConflictStatus(String info, String doctor, String slot) {
        isConflict = true;
        binding.cardAvailabilityStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_rejected_bg));
        binding.cardAvailabilityStatus.setStrokeColor(ContextCompat.getColor(this, R.color.status_rejected_text));

        binding.ivAvailabilityIcon.setImageResource(android.R.drawable.stat_notify_error);
        binding.ivAvailabilityIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_rejected_text)));

        binding.tvAvailabilityTitle.setText("Bentrok Jadwal: Slot ini sudah terpakai untuk dokter dan tanggal tersebut");
        binding.tvAvailabilityTitle.setTextColor(ContextCompat.getColor(this, R.color.status_rejected_text));

        binding.tvAvailabilityDetails.setText("Konflik: " + info + "\nDokter: " + doctor + " | Slot: " + slot);
        binding.tvAvailabilityDetails.setTextColor(ContextCompat.getColor(this, R.color.status_rejected_text));
    }

    private void showAvailableStatus() {
        isConflict = false;
        binding.cardAvailabilityStatus.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_approved_bg));
        binding.cardAvailabilityStatus.setStrokeColor(ContextCompat.getColor(this, R.color.status_approved_text));

        binding.ivAvailabilityIcon.setImageResource(R.drawable.ic_medical_services);
        binding.ivAvailabilityIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_approved_text)));

        binding.tvAvailabilityTitle.setText("Jadwal Dokter Tersedia");
        binding.tvAvailabilityTitle.setTextColor(ContextCompat.getColor(this, R.color.status_approved_text));

        binding.tvAvailabilityDetails.setText("Tidak ada bentrok antrean pada dokter, tanggal, dan slot waktu ini.");
        binding.tvAvailabilityDetails.setTextColor(ContextCompat.getColor(this, R.color.status_approved_text));
    }

    private void approveAppointment() {
        String selectedDoctor = binding.actvDoctor.getText() != null ? binding.actvDoctor.getText().toString().trim() : "";
        String selectedTimeSlot = binding.actvTimeSlot.getText() != null ? binding.actvTimeSlot.getText().toString().trim() : "";

        if (selectedDoctor.isEmpty() || selectedTimeSlot.isEmpty()) {
            Toast.makeText(this, "Pilih dokter dan slot waktu terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isConflict) {
            Toast.makeText(this, "Peringatan: Jadwal yang dipilih masih bentrok. Pilih slot/dokter lain.", Toast.LENGTH_LONG).show();
            return;
        }

        String mappedDept;
        switch (selectedDoctor) {
            case "Dr. Sarah Maya, Sp.KG":
                mappedDept = "Poli Gigi";
                break;
            case "Dr. Budi Santoso, Sp.A":
                mappedDept = "Poli Anak";
                break;
            case "Dr. Hendra Kusuma, Sp.PD":
                mappedDept = "Poli Penyakit Dalam";
                break;
            default:
                mappedDept = "Poli Umum";
                break;
        }

        setLoading(true);

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "Disetujui");
        updates.put("doctorName", selectedDoctor);
        updates.put("timeSlot", selectedTimeSlot);
        updates.put("department", mappedDept);
        updates.put("verifiedAt", FieldValue.serverTimestamp());
        updates.put("rejectionReason", null);

        db.collection("appointments").document(appointmentId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Janji temu berhasil disetujui!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Gagal menyetujui janji temu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void rejectAppointment() {
        String reason = binding.etRejectionReason.getText() != null ? binding.etRejectionReason.getText().toString().trim() : "";

        binding.tilRejectionReason.setError(null);

        if (reason.isEmpty()) {
            binding.tilRejectionReason.setError("Alasan penolakan wajib diisi");
            binding.etRejectionReason.requestFocus();
            return;
        }

        setLoading(true);

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "Ditolak");
        updates.put("rejectionReason", reason);
        updates.put("verifiedAt", FieldValue.serverTimestamp());

        db.collection("appointments").document(appointmentId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Janji temu telah ditolak.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(AdminVerifyActivity.this, "Gagal menolak janji temu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnApprove.setEnabled(!isLoading);
        binding.btnReject.setEnabled(!isLoading);
    }
}
