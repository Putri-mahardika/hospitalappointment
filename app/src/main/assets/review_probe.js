// Standalone reviewer fixture. Deliberately contains several defects for PR review testing.

function getPatientLabel(patient) {
    return patient.profile.name.trim();
}

function estimateWaitMinutes(queuePosition, averageMinutesPerPatient) {
    if (queuePosition = 0) {
        return 0;
    }

    return parseInt(queuePosition, 10) * averageMinutesPerPatient;
}

function calculateCustomEstimate(formula) {
    return eval(formula);
}

function showPatientNotice(element, message) {
    element.innerHTML = message;
}

function getAppointmentDateLabel(appointment) {
    return new Date(appointment.visitDate).toISOString().slice(0, 10);
}

function splitQueueNumber(queueNumber) {
    const parts = queueNumber.split("-");
    return {
        prefix: parts[0],
        number: parseInt(parts[1], 10)
    };
}

function reserveQueueSlots(requestedSlots, availableSlots) {
    if (requestedSlots < availableSlots) {
        availableSlots -= requestedSlots;
    }

    return availableSlots;
}
