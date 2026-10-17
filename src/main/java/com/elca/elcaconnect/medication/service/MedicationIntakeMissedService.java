package com.elca.elcaconnect.medication.service;

import java.time.Instant;

public interface MedicationIntakeMissedService {
    /**
     * Chuyển những intake PENDING đã quá hạn cho phép sang MISSED.
     *
     * @param currentTime thời điểm chạy job theo UTC
     * @return số intake được chuyển sang MISSED
     */
    int markOverdueIntakesAsMissed(Instant currentTime);
}
