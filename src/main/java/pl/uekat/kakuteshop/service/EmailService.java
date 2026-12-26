package pl.uekat.kakuteshop.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final String baseUrl;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.base-url}") String baseUrl,
                        @Value("${app.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.baseUrl = baseUrl;
        this.fromAddress = fromAddress;
    }

    public void sendVerificationEmail(String to, String firstName, String token) {
        String verificationUrl = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/verify")
                .queryParam("token", token)
                .toUriString();

        String subject = "Aktywuj swoje konto w KakuteShop";
        String htmlBody = """
                <div style="font-family: Tahoma, Arial, sans-serif; color: #000;">
                    <h2>Cześć %s!</h2>
                    <p>Dziękujemy za rejestrację w sklepie <strong>KakuteShop</strong>.</p>
                    <p>Kliknij poniższy link, aby potwierdzić adres e-mail i aktywować konto (link jest ważny przez 24 godziny):</p>
                    <p><a href="%s" style="color: #000080; font-weight: bold;">Aktywuj konto teraz</a></p>
                    <p style="font-size: 12px; color: #555;">Jeśli link nie działa, skopiuj ten adres do przeglądarki:<br>%s</p>
                </div>
                """.formatted(escapeHtml(firstName), verificationUrl, verificationUrl);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Nie udało się wysłać wiadomości aktywacyjnej", ex);
        }
    }
    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }


}
