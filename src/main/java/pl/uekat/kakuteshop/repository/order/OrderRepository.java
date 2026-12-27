package pl.uekat.kakuteshop.repository.order;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.order.Order;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"deliveryMethod", "user"})
    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findAllByUserIdOrderByPlacedAtDesc(Long userId);

    boolean existsByOrderNumber(String orderNumber);
}
