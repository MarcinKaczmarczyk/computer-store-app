package pl.uekat.kakuteshop.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.uekat.kakuteshop.model.catalog.Category;
import pl.uekat.kakuteshop.model.order.DeliveryMethod;
import pl.uekat.kakuteshop.model.user.User;
import pl.uekat.kakuteshop.model.user.UserRole;
import pl.uekat.kakuteshop.model.user.UserStatus;
import pl.uekat.kakuteshop.repository.order.DeliveryMethodRepository;
import pl.uekat.kakuteshop.repository.user.UserRepository;
import pl.uekat.kakuteshop.service.catalog.CategoryService;
import pl.uekat.kakuteshop.service.importcatalog.CatalogImportService;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;
    private final CatalogImportService categoryImportService;
    private final DeliveryMethodRepository deliveryMethodRepository;

    DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, CategoryService categoryService, CatalogImportService categoryImportService, DeliveryMethodRepository deliveryMethodRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoryService = categoryService;
        this.categoryImportService = categoryImportService;
        this.deliveryMethodRepository = deliveryMethodRepository;
    }

    @Transactional
    @Override
    public void run(String... args) throws Exception {
        createAdminUser();
        categoryImportService.saveJsonInDb();
        createDeliveryMethods();
    }
    private void createCategory(){
//        categoryService.createCategory();
    }
    private void createAdminUser() {
        System.out.println("robię admina");
        User user = User.create(
                "Admin",
                "Admin",
                "admin@admin.pl",
                passwordEncoder.encode("admin"));
        user.setRole(UserRole.ADMIN);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    private void createDeliveryMethods() {
        createDeliveryMethodIfMissing("Paczkomat InPost", new BigDecimal("14.99"), 2);
        createDeliveryMethodIfMissing("Kurier DPD", new BigDecimal("19.99"), 1);
        createDeliveryMethodIfMissing("Odbiór osobisty w sklepie", BigDecimal.ZERO, 1);
    }

    private void createDeliveryMethodIfMissing(String name, BigDecimal price, int days) {
        if (!deliveryMethodRepository.existsByName(name)) {
            DeliveryMethod method = new DeliveryMethod(name, price);
            method.setEstimatedDeliveryDays(days);
            method.setActive(true);
            deliveryMethodRepository.save(method);
        }
    }

}
