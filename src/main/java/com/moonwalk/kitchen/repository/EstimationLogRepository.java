package com.moonwalk.kitchen.repository;

import com.moonwalk.kitchen.domain.EstimationLog;
import com.moonwalk.kitchen.dto.EstimationLogResponse;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstimationLogRepository extends JpaRepository<EstimationLog, Long> {

    /** Full entities: used when we need to change the rows (closing the log of a finished order). */
    List<EstimationLog> findByOrderId(Long orderId);

    /** Same rows, but only the columns of EstimationLogResponse, ready to be returned as JSON. */
    List<EstimationLogResponse> findEstimationsByOrderIdOrderByLoggedAtAscIdAsc(Long orderId);
}
