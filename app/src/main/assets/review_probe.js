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
