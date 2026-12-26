package pl.uekat.kakuteshop.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.uekat.kakuteshop.model.catalog.Category;
import pl.uekat.kakuteshop.model.user.User;
import pl.uekat.kakuteshop.model.user.UserRole;
import pl.uekat.kakuteshop.model.user.UserStatus;
import pl.uekat.kakuteshop.repository.user.UserRepository;
import pl.uekat.kakuteshop.service.catalog.CategoryService;
import pl.uekat.kakuteshop.service.importcatalog.CatalogImportService;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryService categoryService;
    private final CatalogImportService categoryImportService;

    DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, CategoryService categoryService, CatalogImportService categoryImportService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.categoryService = categoryService;
        this.categoryImportService = categoryImportService;
    }

    @Transactional
    @Override
    public void run(String... args) throws Exception {
        createAdminUser();
        categoryImportService.saveJsonInDb();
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
}
