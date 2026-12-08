package com.moonwalk.kitchen.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "customer_order",
        indexes = @Index(name = "idx_order_restaurant_status", columnList = "restaurant_id, status"),
        uniqueConstraints = @UniqueConstraint(
                name = "uk_order_restaurant_number",
                columnNames = {"restaurant_id", "order_number"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Per-restaurant sequential order number starting at 1 for each restaurant. */
    @Column(name = "order_number")
    private Integer orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.QUEUED;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** The moment the customer-facing countdown reaches zero. */
    @Setter
    @Column(name = "estimated_ready_at")
    private Instant estimatedReadyAt;

    @Setter
    @Column(name = "completed_at")
    private Instant completedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public CustomerOrder(Restaurant restaurant, int orderNumber, Instant createdAt) {
        this.restaurant = restaurant;
        this.orderNumber = orderNumber;
        this.createdAt = createdAt;
    }

    public void addItem(Dish dish, int quantity) {
        items.add(new OrderItem(this, dish, quantity));
    }
}
