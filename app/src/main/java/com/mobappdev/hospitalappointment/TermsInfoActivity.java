package com.mobappdev.hospitalappointment;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.mobappdev.hospitalappointment.databinding.ActivityTermsInfoBinding;

import java.text.NumberFormat;
import java.util.Locale;

public class TermsInfoActivity extends AppCompatActivity {

    private ActivityTermsInfoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTermsInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupOptions();
        binding.btnCalculate.setOnClickListener(v -> calculateEstimate());
        binding.btnSendMessage.setOnClickListener(v ->
                Toast.makeText(this, "Kalkulator antrean siap digunakan.", Toast.LENGTH_SHORT).show());
        binding.btnClose.setOnClickListener(v -> finish());
    }

    private void setupOptions() {
        ArrayAdapter<String> departmentAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Poli Umum", "Poli Gigi", "Poli Anak", "Poli Penyakit Dalam"});
        departmentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spDepartment.setAdapter(departmentAdapter);

        ArrayAdapter<String> visitTypeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"Kunjungan Pertama", "Kontrol Lanjutan"});
        visitTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spVisitType.setAdapter(visitTypeAdapter);
    }

    private void calculateEstimate() {
        String queueInput = binding.etQueueNumber.getText().toString().trim();
        int queuePosition;
        try {
            queuePosition = Integer.parseInt(queueInput);
        } catch (NumberFormatException exception) {
            binding.etQueueNumber.setError("Masukkan nomor antrean yang valid");
            return;
        }

        if (queuePosition < 1 || queuePosition > 100) {
            binding.etQueueNumber.setError("Nomor antrean harus antara 1 dan 100");
            return;
        }

        int minutesPerPatient;
        int baseCost;
        switch (binding.spDepartment.getSelectedItemPosition()) {
            case 1:
                minutesPerPatient = 30;
                baseCost = 120_000;
                break;
            case 2:
                minutesPerPatient = 20;
                baseCost = 100_000;
                break;
            case 3:
                minutesPerPatient = 25;
                baseCost = 135_000;
                break;
            default:
                minutesPerPatient = 15;
                baseCost = 75_000;
                break;
        }

        int patientsAhead = queuePosition - 1;
        int waitMinutes = patientsAhead * minutesPerPatient;
        int callTimeMinutes = 8 * 60 + waitMinutes;
        String callTime = String.format(Locale.getDefault(), "%02d:%02d WIB",
                callTimeMinutes / 60, callTimeMinutes % 60);

        int totalCost = baseCost;
        boolean firstVisit = binding.spVisitType.getSelectedItemPosition() == 0;
        if (firstVisit) {
            totalCost += 25_000;
        }
        String formattedCost = "Rp " + NumberFormat.getNumberInstance(new Locale("id", "ID"))
                .format(totalCost);

        binding.tvWaitTime.setText(waitMinutes + " menit (" + patientsAhead + " pasien sebelum Anda)");
        binding.tvCallTime.setText(callTime);
        binding.tvCost.setText(formattedCost + (firstVisit ? " (termasuk biaya registrasi)" : ""));
        binding.layoutResult.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Estimasi antrean berhasil dihitung.", Toast.LENGTH_SHORT).show();
    }
}
