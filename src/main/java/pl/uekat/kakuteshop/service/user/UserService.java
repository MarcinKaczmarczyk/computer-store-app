package pl.uekat.kakuteshop.service.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uekat.kakuteshop.exception.EmailAlreadyExistsException;
import pl.uekat.kakuteshop.exception.InvalidTokenException;
import pl.uekat.kakuteshop.model.security.VerificationToken;
import pl.uekat.kakuteshop.model.security.dto.RegisterUserRequest;
import pl.uekat.kakuteshop.model.user.User;
import pl.uekat.kakuteshop.model.user.UserStatus;
import pl.uekat.kakuteshop.repository.security.VerificationTokenRepository;
import pl.uekat.kakuteshop.repository.user.UserRepository;
import pl.uekat.kakuteshop.service.EmailService;

import java.time.Instant;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository,
                       VerificationTokenRepository tokenRepository,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void register(RegisterUserRequest request) throws EmailAlreadyExistsException {
        String normalizedEmail = User.normalizeEmail(request.email());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException("Konto o tym adresie e-mail już istnieje");
        }

        User user = User.create(request.firstName().trim(),
                request.lastName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        VerificationToken token = VerificationToken.create(savedUser);

        tokenRepository.save(token);
        emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getFirstName(), token.getToken());
    }
    @Transactional
    public void verifyAccount(String tokenValue) {
        VerificationToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new InvalidTokenException("Nieprawidłowy token aktywacyjny"));

        if (token.getExpiresAt().isBefore(Instant.now())) {
            tokenRepository.delete(token);
            throw new InvalidTokenException("Token wygasł");
        }

        User user = token.getUser();
        if (user.getStatus() == UserStatus.UNVERIFIED) {
            user.setStatus(UserStatus.ACTIVE);
        }

        tokenRepository.delete(token);
    }
}