package pl.uekat.kakuteshop.repository.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.user.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
}
