package com.moonwalk.kitchen.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One row for every estimation we make. We store the estimate when the order is placed and fill in
 * the real elapsed time when the order is finished, so we can compare "estimated" with "actual".
 * Both are counted in seconds from the moment the order was created.
 */
@Entity
@Table(name = "estimation_log", indexes = @Index(name = "idx_estlog_order", columnList = "order_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EstimationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    /** When the estimation was done. */
    @Column(name = "logged_at", nullable = false)
    private Instant loggedAt;

    /** Which strategy was used (FIFO, STATION_AWARE ...) or FALLBACK if the strategy failed. */
    @Column(nullable = false, length = 60)
    private String algorithm;

    @Column(name = "estimated_seconds", nullable = false)
    private long estimatedSeconds;

    /** Empty until the order is finished. */
    @Column(name = "elapsed_seconds")
    private Long elapsedSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    /** How many other orders were waiting in the kitchen at that time. */
    @Column(name = "queue_length", nullable = false)
    private int queueLength;

    public EstimationLog(Long orderId, Long restaurantId, Instant loggedAt, String algorithm,
                         long estimatedSeconds, OrderStatus status, int queueLength) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.loggedAt = loggedAt;
        this.algorithm = algorithm;
        this.estimatedSeconds = estimatedSeconds;
        this.status = status;
        this.queueLength = queueLength;
    }

    /** Called when the order is finished. */
    public void close(long elapsedSeconds, OrderStatus finalStatus) {
        this.elapsedSeconds = elapsedSeconds;
        this.status = finalStatus;
    }
}
