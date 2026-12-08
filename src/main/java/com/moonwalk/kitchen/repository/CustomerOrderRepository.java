package com.moonwalk.kitchen.repository;

import com.moonwalk.kitchen.domain.CustomerOrder;
import com.moonwalk.kitchen.domain.OrderStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    /**
     * Every item of every order that is still in the kitchen (QUEUED / PREPARING), oldest order first.
     * One query gives us the whole backlog.
     */
    @Query("""
            select o.id as orderId, o.createdAt as createdAt, i.dish.id as dishId, i.quantity as quantity
            from OrderItem i join i.order o
            where o.restaurant.id = :restaurantId and o.status in :statuses
            order by o.createdAt, o.id, i.id
            """)
    List<ActiveItemRow> findItemRows(@Param("restaurantId") Long restaurantId,
                                     @Param("statuses") Collection<OrderStatus> statuses);

    List<CustomerOrder> findByRestaurantIdOrderByCreatedAtDescIdDesc(Long restaurantId);

    @Query("select coalesce(max(o.orderNumber), 0) from CustomerOrder o where o.restaurant.id = :restaurantId")
    int findMaxOrderNumberByRestaurantId(@Param("restaurantId") Long restaurantId);
}
