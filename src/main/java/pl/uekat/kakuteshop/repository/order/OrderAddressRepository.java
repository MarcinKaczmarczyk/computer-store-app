package pl.uekat.kakuteshop.repository.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.order.OrderAddress;

import java.util.List;

@Repository
public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {

    List<OrderAddress> findAllByOrderId(Long orderId);
}
