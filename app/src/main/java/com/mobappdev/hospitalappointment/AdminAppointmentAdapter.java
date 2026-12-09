package com.mobappdev.hospitalappointment;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mobappdev.hospitalappointment.databinding.ItemAdminAppointmentBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

import java.util.List;

public class AdminAppointmentAdapter extends RecyclerView.Adapter<AdminAppointmentAdapter.ViewHolder> {

    public interface OnAdminAppointmentClickListener {
        void onItemClick(Appointment appointment);
        void onVerifyClick(Appointment appointment);
    }

    private final Context context;
    private final List<Appointment> appointmentList;
    private final OnAdminAppointmentClickListener listener;

    public AdminAppointmentAdapter(Context context, List<Appointment> appointmentList, OnAdminAppointmentClickListener listener) {
        this.context = context;
        this.appointmentList = appointmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminAppointmentBinding binding = ItemAdminAppointmentBinding.inflate(LayoutInflater.from(context), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);
        holder.bind(appointment, listener);
    }

    @Override
    public int getItemCount() {
        return appointmentList != null ? appointmentList.size() : 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminAppointmentBinding binding;

        public ViewHolder(ItemAdminAppointmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Appointment appointment, OnAdminAppointmentClickListener listener) {
            binding.tvDepartment.setText(appointment.getDepartment());
            binding.tvDoctorName.setText(appointment.getDoctorName() != null ? appointment.getDoctorName() : "");
            binding.tvQueueNumber.setText(appointment.getQueueNumber());
            binding.tvPatientName.setText("Pasien: " + (appointment.getPatientName() != null ? appointment.getPatientName() : "-"));
            binding.tvPhone.setText("Telp: " + (appointment.getPhone() != null ? appointment.getPhone() : "-"));
            binding.tvDateTime.setText(appointment.getVisitDate() + " | " + appointment.getTimeSlot());
            binding.tvVisitType.setText("Jenis: " + (appointment.getVisitType() != null ? appointment.getVisitType() : "-"));
            binding.tvComplaint.setText("Keluhan: " + (appointment.getComplaint() != null ? appointment.getComplaint() : "-"));

            String status = appointment.getStatus() != null ? appointment.getStatus() : "Terjadwal";
            binding.tvStatus.setText(status);

            if ("Disetujui".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_approved_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_approved_text));
            } else if ("Ditolak".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_rejected_text));
            } else if ("Dibatalkan".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_cancelled_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled_text));
            } else {
                // Terjadwal / Menunggu Verifikasi
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text));
            }

            binding.cardAdminAppointment.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(appointment);
                }
            });

            binding.btnVerify.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVerifyClick(appointment);
                }
            });
        }
    }
}
