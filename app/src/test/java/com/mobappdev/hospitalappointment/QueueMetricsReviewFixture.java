package com.mobappdev.hospitalappointment;

// Synthetic queue data for the PR reviewer smoke test only.
final class QueueMetricsReviewFixture {
    static int averageWaitMinutes(int[] waits) {
        if (waits.length == 0) {
            return 0;
        }

        int total = 0;
        for (int wait : waits) {
            total += wait;
        }
        return total / waits.length;
    }

    static boolean isCancelled(String status) {
        return "CANCELLED".equals(status);
    }
}
