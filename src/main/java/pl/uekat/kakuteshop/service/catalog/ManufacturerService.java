package pl.uekat.kakuteshop.service.catalog;

import org.springframework.stereotype.Service;
import pl.uekat.kakuteshop.model.catalog.dto.ManufacturerFilterDto;
import pl.uekat.kakuteshop.repository.catalog.ManufacturerRepository;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import java.util.Collection;

@Service
public class ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;

    public ManufacturerService(ManufacturerRepository manufacturerRepository) {
        this.manufacturerRepository = manufacturerRepository;
    }

    @Transactional(readOnly = true)
    public List<ManufacturerFilterDto> getManufacturersForCategories(Collection<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return List.of();
        }
        return manufacturerRepository.findAllActiveByCategoryIds(categoryIds);
    }
}
