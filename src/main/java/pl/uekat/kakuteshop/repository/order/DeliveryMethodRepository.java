package pl.uekat.kakuteshop.repository.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.order.DeliveryMethod;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryMethodRepository extends JpaRepository<DeliveryMethod, Long> {

    List<DeliveryMethod> findAllByActiveTrueOrderByPriceAsc();

    Optional<DeliveryMethod> findByIdAndActiveTrue(Long id);

    boolean existsByName(String name);
}
