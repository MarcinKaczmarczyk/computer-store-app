package pl.uekat.kakuteshop.model.review.dto;

import java.time.Instant;

public record ReviewDto(
        Long id,
        String authorName,
        int rating,
        String title,
        String content,
        boolean verifiedPurchase,
        Instant createdAt
) {
    public ReviewDto(Long id,
                     String firstName,
                     String lastName,
                     int rating,
                     String title,
                     String content,
                     boolean verifiedPurchase,
                     Instant createdAt) {
        this(id, formatAuthor(firstName, lastName), rating, title, content, verifiedPurchase, createdAt);
    }

    private static String formatAuthor(String firstName, String lastName) {
        String safeFirst = firstName == null ? "" : firstName.trim();
        String safeLast = lastName == null ? "" : lastName.trim();
        if (safeLast.isEmpty()) {
            return safeFirst;
        }
        return safeFirst + " " + safeLast.charAt(0) + ".";
    }
}
