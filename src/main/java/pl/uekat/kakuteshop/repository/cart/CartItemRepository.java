package pl.uekat.kakuteshop.repository.cart;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.cart.CartItem;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = {"product"})
    List<CartItem> findAllByCartIdOrderByCreatedAtAsc(Long cartId);

    @EntityGraph(attributePaths = {"product"})
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
}
