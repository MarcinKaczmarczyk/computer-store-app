package pl.uekat.kakuteshop.service.catalog;

import org.springframework.stereotype.Service;
import pl.uekat.kakuteshop.model.catalog.AttributeDefinition;
import pl.uekat.kakuteshop.model.catalog.dto.AttributeDefinitionCreator;
import pl.uekat.kakuteshop.repository.catalog.AttributeDefinitionRepository;

@Service
public class AttributeDefinitionService {

    private final AttributeDefinitionRepository attDefRepository;

    public AttributeDefinitionService(AttributeDefinitionRepository attDefRepository) {
        this.attDefRepository = attDefRepository;
    }

    public void createAttributeDefinition(AttributeDefinitionCreator creator) {
        AttributeDefinition attrDef = AttributeDefinition.create(creator.name(), creator.dataType(), creator.unit());
        attDefRepository.save(attrDef);
    }
}
