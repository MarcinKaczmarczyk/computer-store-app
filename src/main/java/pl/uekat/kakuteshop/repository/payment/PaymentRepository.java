package pl.uekat.kakuteshop.repository.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.payment.Payment;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("""
            select p
            from Payment p
            join fetch p.order o
            left join fetch o.user
            where p.id = :id
            """)
    Optional<Payment> findWithOrderById(@Param("id") Long id);

    Optional<Payment> findFirstByOrderIdOrderByCreatedAtDesc(Long orderId);
}
