package com.mobappdev.hospitalappointment;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mobappdev.hospitalappointment.databinding.ItemAppointmentBinding;
import com.mobappdev.hospitalappointment.model.Appointment;

import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    public interface OnAppointmentClickListener {
        void onItemClick(Appointment appointment);
        void onCancelClick(Appointment appointment, int position);
    }

    private final Context context;
    private final List<Appointment> appointmentList;
    private final OnAppointmentClickListener listener;

    public AppointmentAdapter(Context context, List<Appointment> appointmentList, OnAppointmentClickListener listener) {
        this.context = context;
        this.appointmentList = appointmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAppointmentBinding binding = ItemAppointmentBinding.inflate(LayoutInflater.from(context), parent, false);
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
        private final ItemAppointmentBinding binding;

        public ViewHolder(ItemAppointmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Appointment appointment, OnAppointmentClickListener listener) {
            binding.tvDepartment.setText(appointment.getDepartment());
            binding.tvDoctorName.setText(appointment.getDoctorName() != null ? appointment.getDoctorName() : "");
            binding.tvQueueNum.setText(appointment.getQueueNumber());
            binding.tvDateTime.setText(appointment.getVisitDate() + " | " + appointment.getTimeSlot());
            binding.tvPatientName.setText("Pasien: " + (appointment.getPatientName() != null ? appointment.getPatientName() : ""));

            String status = appointment.getStatus() != null ? appointment.getStatus() : "Menunggu Verifikasi";
            binding.tvStatus.setText(status);

            if ("Disetujui".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_approved_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_approved_text));
                binding.btnCancel.setVisibility(View.VISIBLE);
                binding.tvRejectionReason.setVisibility(View.GONE);
            } else if ("Ditolak".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_rejected_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_rejected_text));
                binding.btnCancel.setVisibility(View.GONE);
                if (appointment.getRejectionReason() != null && !appointment.getRejectionReason().isEmpty()) {
                    binding.tvRejectionReason.setText("Alasan Penolakan: " + appointment.getRejectionReason());
                    binding.tvRejectionReason.setVisibility(View.VISIBLE);
                } else {
                    binding.tvRejectionReason.setVisibility(View.GONE);
                }
            } else if ("Dibatalkan".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_cancelled_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_cancelled_text));
                binding.btnCancel.setVisibility(View.GONE);
                binding.tvRejectionReason.setVisibility(View.GONE);
            } else if ("Selesai".equalsIgnoreCase(status)) {
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_completed_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_completed_text));
                binding.btnCancel.setVisibility(View.GONE);
                binding.tvRejectionReason.setVisibility(View.GONE);
            } else {
                // Menunggu Verifikasi / Terjadwal
                binding.tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_pending_bg)));
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text));
                binding.btnCancel.setVisibility(View.VISIBLE);
                binding.tvRejectionReason.setVisibility(View.GONE);
            }

            binding.cardAppointment.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(appointment);
                }
            });

            binding.btnCancel.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onCancelClick(appointment, pos);
                }
            });
        }
    }
}
