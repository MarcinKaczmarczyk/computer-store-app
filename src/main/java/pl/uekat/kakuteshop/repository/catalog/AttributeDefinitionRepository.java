package pl.uekat.kakuteshop.repository.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.uekat.kakuteshop.model.catalog.AttributeDefinition;

@Repository
public interface AttributeDefinitionRepository extends JpaRepository<AttributeDefinition, Long> {
    boolean existsByName(String name);

    AttributeDefinition findByName(String name);
}
