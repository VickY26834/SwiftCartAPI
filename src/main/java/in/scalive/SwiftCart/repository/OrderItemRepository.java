package in.scalive.SwiftCart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.scalive.SwiftCart.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long>{

}
