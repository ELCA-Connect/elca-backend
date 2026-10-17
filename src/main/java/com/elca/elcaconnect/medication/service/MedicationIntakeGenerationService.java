package com.elca.elcaconnect.medication.service;

import java.time.Instant;

public interface MedicationIntakeGenerationService {
    /**
     * Sinh các MedicationIntake PENDING từ những schedule đang hoạt động
     * trong khoảng look-back và look-ahead đã cấu hình.
     *
     * @param currentTime thời điểm chạy job theo UTC
     * @return số intake mới được tạo
     */
    int generatePendingIntakes(Instant currentTime);
}
