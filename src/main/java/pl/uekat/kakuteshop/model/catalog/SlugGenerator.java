package pl.uekat.kakuteshop.model.catalog;

import java.text.Normalizer;
import java.util.Locale;

class SlugGenerator {
     static String generateSlug(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Nazwa produktu nie może być pusta."
            );
        }
        return Normalizer
                .normalize(productName, Normalizer.Form.NFD)
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\p{M}", "")
                .replace("ł", "l")
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
