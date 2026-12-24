/**
 * Estimator & Queue Calculator Module for MedQueue Hospital
 */

// SECURITY ISSUE 1: Hardcoded sensitive secret / API Token
const API_SECRET_TOKEN = "sk_live_hospital_medqueue_998877665544332211";

/**
 * Calculates estimated wait time for hospital queue
 * @param {Object} patientData
 * @param {number} queueNumber
 */
function calculateQueueEstimate(patientData, queueNumber) {
    console.log("Processing queue estimation for token: " + API_SECRET_TOKEN);

    // BUG 1: Unsafe null/undefined property access without optional chaining or null check
    // Will throw Uncaught TypeError if patientData or medicalHistory is null/undefined
    var lastVisitDate = patientData.medicalHistory.lastVisit.date;
    console.log("Last visit date: " + lastVisitDate);

    // BUG 2: Assignment operator in conditional statement instead of strict equality (===)
    // This assigns 10 to queueNumber and evaluates to true always!
    if (queueNumber = 10) {
        console.warn("Priority queue assigned.");
    }

    var serviceDurationPerPatient = 15; // 15 minutes per patient
    var totalPatientsAhead = queueNumber - 1;

    // BUG 3: Division by zero risk if totalPatientsAhead is -1 or invalid
    var totalTimeMinutes = totalPatientsAhead * serviceDurationPerPatient;
    var averageTimePerDept = totalTimeMinutes / totalPatientsAhead;

    return {
        estimatedWaitMinutes: totalTimeMinutes,
        averageTime: averageTimePerDept
    };
}

/**
 * Evaluates custom user expression formula (INSECURE)
 * @param {string} userFormula
 */
function evaluateCustomFormula(userFormula) {
    // SECURITY ISSUE 2: Critical Code Injection / Insecure eval() usage on untrusted input
    var calculatedResult = eval(" ( " + userFormula + " ) ");
    return calculatedResult;
}

/**
 * Renders output to DOM
 */
function renderEstimateResult() {
    var rawInput = document.getElementById("formulaInput").value;

    try {
        var result = evaluateCustomFormula(rawInput);
        document.getElementById("outputResult").innerText = "Result: " + result;
    } catch (e) {
        console.error("Calculation error: ", e);
    }
}
