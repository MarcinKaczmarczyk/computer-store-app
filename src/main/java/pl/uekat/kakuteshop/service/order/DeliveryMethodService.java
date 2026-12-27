package pl.uekat.kakuteshop.service.order;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.uekat.kakuteshop.model.order.DeliveryMethod;
import pl.uekat.kakuteshop.model.order.dto.DeliveryMethodDto;
import pl.uekat.kakuteshop.repository.order.DeliveryMethodRepository;

import java.util.List;

@Service
public class DeliveryMethodService {

    private final DeliveryMethodRepository deliveryMethodRepository;

    public DeliveryMethodService(DeliveryMethodRepository deliveryMethodRepository) {
        this.deliveryMethodRepository = deliveryMethodRepository;
    }

    @Transactional(readOnly = true)
    public List<DeliveryMethodDto> getActiveDeliveryMethods() {
        return deliveryMethodRepository.findAllByActiveTrueOrderByPriceAsc().stream()
                .map(dm -> new DeliveryMethodDto(
                        dm.getId(),
                        dm.getName(),
                        dm.getPrice(),
                        dm.getEstimatedDeliveryDays()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public DeliveryMethod getActiveDeliveryMethodEntity(Long id) {
        return deliveryMethodRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Wybrana metoda dostawy jest niedostępna."
                ));
    }
}
