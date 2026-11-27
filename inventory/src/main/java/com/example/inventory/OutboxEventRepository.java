package com.example.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

	@Query("""
			select coalesce(max(t.cnt), 0)
			from (
				select count(e) as cnt
				from OutboxEvent e join Order o on o.id = e.orderId
				where o.status = :status and e.type = :type
				group by e.orderId
			) t
			""")
	long findMaxCountByOrderStatusAndType(OrderStatus status, String type);

}
