package com.mobappdev.hospitalappointment;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mobappdev.hospitalappointment.databinding.ActivityBookingFormBinding;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookingFormActivity extends AppCompatActivity {

    private ActivityBookingFormBinding binding;
    private FirebaseFirestore db;
    private String userId = "";
    private final String[] departments = {"Poli Umum", "Poli Gigi", "Poli Anak", "Poli Penyakit Dalam"};
    private final String[] timeSlots = {"08:00 - 10:00", "10:00 - 12:00", "13:00 - 15:00"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        if (getIntent() != null) {
            userId = getIntent().getStringExtra("userId");
            String fullName = getIntent().getStringExtra("fullName");
            if (fullName != null && !fullName.isEmpty()) {
                binding.etPatientName.setText(fullName);
            }
        }

        if (userId == null || userId.isEmpty()) {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                userId = currentUser.getUid();
            }
        }

        setupDropdowns();
        setupDatePicker();
        loadUserDataIfEmpty();

        binding.btnSubmitBooking.setOnClickListener(v -> submitBooking());
    }

    private void setupDropdowns() {
        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, departments);
        binding.actvDepartment.setAdapter(deptAdapter);
        binding.actvDepartment.setText(departments[0], false);

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, timeSlots);
        binding.actvTimeSlot.setAdapter(timeAdapter);
        binding.actvTimeSlot.setText(timeSlots[0], false);
    }

    private void setupDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        String defaultDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
        binding.etVisitDate.setText(defaultDate);

        binding.etVisitDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(BookingFormActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                                selectedYear, selectedMonth + 1, selectedDay);
                        binding.etVisitDate.setText(selectedDate);
                    }, year, month, day);

            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
        });
    }

    private void loadUserDataIfEmpty() {
        if (userId != null && !userId.isEmpty()) {
            db.collection("users").document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            if (binding.etPatientName.getText() == null || binding.etPatientName.getText().toString().trim().isEmpty()) {
                                String name = documentSnapshot.getString("fullName");
                                if (name != null) binding.etPatientName.setText(name);
                            }
                            String phone = documentSnapshot.getString("phone");
                            if (phone != null && (binding.etPhone.getText() == null || binding.etPhone.getText().toString().trim().isEmpty())) {
                                binding.etPhone.setText(phone);
                            }
                        }
                    });
        }
    }

    private void submitBooking() {
        String patientName = binding.etPatientName.getText() != null ? binding.etPatientName.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
        String department = binding.actvDepartment.getText() != null ? binding.actvDepartment.getText().toString().trim() : "";
        String visitDate = binding.etVisitDate.getText() != null ? binding.etVisitDate.getText().toString().trim() : "";
        String timeSlot = binding.actvTimeSlot.getText() != null ? binding.actvTimeSlot.getText().toString().trim() : "";
        String complaint = binding.etComplaint.getText() != null ? binding.etComplaint.getText().toString().trim() : "";
        String passwordPin = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString().trim() : "";

        binding.tilPatientName.setError(null);
        binding.tilPhone.setError(null);
        binding.tilDepartment.setError(null);
        binding.tilVisitDate.setError(null);
        binding.tilTimeSlot.setError(null);
        binding.tilComplaint.setError(null);
        binding.tilConfirmPassword.setError(null);

        if (patientName.isEmpty()) {
            binding.tilPatientName.setError("Nama pasien wajib diisi");
            binding.etPatientName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            binding.tilPhone.setError("Nomor telepon wajib diisi");
            binding.etPhone.requestFocus();
            return;
        }

        if (phone.length() < 10) {
            binding.tilPhone.setError("Nomor telepon minimal 10 digit");
            binding.etPhone.requestFocus();
            return;
        }

        if (department.isEmpty()) {
            binding.tilDepartment.setError("Pilih poliklinik");
            return;
        }

        if (visitDate.isEmpty()) {
            binding.tilVisitDate.setError("Pilih tanggal kunjungan");
            return;
        }

        if (timeSlot.isEmpty()) {
            binding.tilTimeSlot.setError("Pilih waktu kunjungan");
            return;
        }

        if (complaint.isEmpty()) {
            binding.tilComplaint.setError("Keluhan wajib diisi");
            binding.etComplaint.requestFocus();
            return;
        }

        if (passwordPin.isEmpty()) {
            binding.tilConfirmPassword.setError("Password / PIN konfirmasi wajib diisi");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        if (passwordPin.length() < 6) {
            binding.tilConfirmPassword.setError("Password / PIN minimal 6 karakter");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        if (!binding.cbTerms.isChecked()) {
            Toast.makeText(this, "Anda harus menyetujui syarat & ketentuan rumah sakit", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedRadioId = binding.rgVisitType.getCheckedRadioButtonId();
        String visitType = (checkedRadioId == R.id.rbFollowUp) ? "Kontrol Lanjutan" : "Kunjungan Pertama";

        String doctorName;
        String deptPrefix;
        switch (department) {
            case "Poli Gigi":
                doctorName = "Dr. Sarah Maya, Sp.KG";
                deptPrefix = "G";
                break;
            case "Poli Anak":
                doctorName = "Dr. Budi Santoso, Sp.A";
                deptPrefix = "A";
                break;
            case "Poli Penyakit Dalam":
                doctorName = "Dr. Hendra Kusuma, Sp.PD";
                deptPrefix = "D";
                break;
            default:
                doctorName = "Dr. Andi Wijaya, Sp.PD";
                deptPrefix = "U";
                break;
        }

        String queueNumber = deptPrefix + "-" + String.format(Locale.getDefault(), "%03d", (int) (Math.random() * 900 + 100));

        setLoading(true);

        String appointmentId = db.collection("appointments").document().getId();

        Map<String, Object> appointmentMap = new HashMap<>();
        appointmentMap.put("appointmentId", appointmentId);
        appointmentMap.put("userId", userId);
        appointmentMap.put("patientName", patientName);
        appointmentMap.put("phone", phone);
        appointmentMap.put("department", department);
        appointmentMap.put("doctorName", doctorName);
        appointmentMap.put("visitDate", visitDate);
        appointmentMap.put("timeSlot", timeSlot);
        appointmentMap.put("visitType", visitType);
        appointmentMap.put("complaint", complaint);
        appointmentMap.put("queueNumber", queueNumber);
        appointmentMap.put("status", "Menunggu Verifikasi");
        appointmentMap.put("createdAt", FieldValue.serverTimestamp());

        db.collection("appointments")
                .document(appointmentId)
                .set(appointmentMap)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(BookingFormActivity.this, "Janji temu berhasil diajukan!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(BookingFormActivity.this, TicketDetailActivity.class);
                    intent.putExtra("appointmentId", appointmentId);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(BookingFormActivity.this, "Gagal membuat janji temu: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSubmitBooking.setEnabled(!isLoading);
    }
}
