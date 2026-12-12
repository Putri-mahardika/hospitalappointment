package com.mobappdev.hospitalappointment.model;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Appointment {
    private String appointmentId;
    private String userId;
    private String patientName;
    private String phone;
    private String department;
    private String doctorName;
    private String visitDate;
    private String timeSlot;
    private String visitType;
    private String complaint;
    private String queueNumber;
    private String status;
    private String rejectionReason;
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date verifiedAt;

    public Appointment() {
        // Default constructor required for Firestore serialization
    }

    public Appointment(String appointmentId, String userId, String patientName, String phone,
                       String department, String doctorName, String visitDate, String timeSlot,
                       String visitType, String complaint, String queueNumber, String status) {
        this.appointmentId = appointmentId;
        this.userId = userId;
        this.patientName = patientName;
        this.phone = phone;
        this.department = department;
        this.doctorName = doctorName;
        this.visitDate = visitDate;
        this.timeSlot = timeSlot;
        this.visitType = visitType;
        this.complaint = complaint;
        this.queueNumber = queueNumber;
        this.status = status;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getVisitType() {
        return visitType;
    }

    public void setVisitType(String visitType) {
        this.visitType = visitType;
    }

    public String getComplaint() {
        return complaint;
    }

    public void setComplaint(String complaint) {
        this.complaint = complaint;
    }

    public String getQueueNumber() {
        return queueNumber;
    }

    public void setQueueNumber(String queueNumber) {
        this.queueNumber = queueNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Date verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
