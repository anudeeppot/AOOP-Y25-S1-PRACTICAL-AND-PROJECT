import java.time.Instant;
import java.time.Duration;
import java.util.*;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Case Study 5: User Accounts, Email Verification and Contact Details
 * Demonstrates value objects, email normalization, pending/verified states,
 * one-time token expiry, account lifecycle, and duplicate email prevention.
 *
 * Compile: javac CaseStudy5UserAccounts.java
 * Run:     java CaseStudy5UserAccounts
 */
public class CaseStudy5UserAccounts {

    record EmailAddress(String value) {
        private static final String BASIC =
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

        EmailAddress {
            if (value == null) throw new IllegalArgumentException("Email required");
            value = value.trim().toLowerCase(Locale.ROOT);
            if (!value.matches(BASIC))
                throw new IllegalArgumentException("Invalid email format");
        }
    }

    record PhoneNumber(String e164) {
        PhoneNumber {
            if (e164 == null || !e164.matches("\\+[1-9][0-9]{7,14}"))
                throw new IllegalArgumentException("Use a valid E.164 phone number");
        }
    }

    record PostalAddress(String street, String city, String postalCode, String country) {
        PostalAddress {
            if (blank(street) || blank(city) || blank(postalCode) || blank(country))
                throw new IllegalArgumentException("All address fields are required");
        }
        private static boolean blank(String s) {
            return s == null || s.isBlank();
        }
    }

    record VerificationToken(String tokenHash, Instant expiresAt) {
        VerificationToken {
            Objects.requireNonNull(tokenHash);
            Objects.requireNonNull(expiresAt);
        }
        boolean isExpired(Instant now) {
            return !now.isBefore(expiresAt);
        }
    }

    sealed interface EmailVerification permits PendingEmail, VerifiedEmail { }
    record PendingEmail(VerificationToken token) implements EmailVerification {
        PendingEmail { Objects.requireNonNull(token); }
    }
    record VerifiedEmail(Instant verifiedAt) implements EmailVerification {
        VerifiedEmail { Objects.requireNonNull(verifiedAt); }
    }

    enum AccountStatus { ACTIVE, SUSPENDED, DELETED }

    static class UserAccount {
        private final UUID id = UUID.randomUUID();
        private EmailAddress email;
        private Optional<PhoneNumber> phone;
        private Optional<PostalAddress> address;
        private EmailVerification verification;
        private AccountStatus status = AccountStatus.ACTIVE;

        UserAccount(EmailAddress email, Optional<PhoneNumber> phone,
                   Optional<PostalAddress> address, VerificationToken token) {
            this.email = Objects.requireNonNull(email);
            this.phone = phone == null ? Optional.empty() : phone;
            this.address = address == null ? Optional.empty() : address;
            this.verification = new PendingEmail(Objects.requireNonNull(token));
        }

        boolean canLogin() {
            return status == AccountStatus.ACTIVE
                    && verification instanceof VerifiedEmail;
        }

        void verifyEmail(String rawToken, Instant now) {
            if (!(verification instanceof PendingEmail pending))
                throw new IllegalStateException("Email is not pending verification");
            VerificationToken stored = pending.token();
            if (stored.isExpired(now))
                throw new IllegalArgumentException("Verification token expired");
            String submittedHash = hashToken(rawToken);
            if (!constantTimeEquals(submittedHash, stored.tokenHash()))
                throw new IllegalArgumentException("Invalid verification token");
            verification = new VerifiedEmail(now);
        }

        void suspend() {
            if (status == AccountStatus.DELETED)
                throw new IllegalStateException("Deleted account cannot be suspended");
            status = AccountStatus.SUSPENDED;
        }

        void activate() {
            if (status != AccountStatus.SUSPENDED)
                throw new IllegalStateException("Only suspended account can be activated");
            status = AccountStatus.ACTIVE;
        }

        void delete() {
            status = AccountStatus.DELETED;
        }

        void changeEmail(EmailAddress newEmail, VerificationToken newToken) {
            // This simple example immediately switches to the new pending email.
            // Production systems often retain the old verified address until confirmation.
            this.email = Objects.requireNonNull(newEmail);
            this.verification = new PendingEmail(Objects.requireNonNull(newToken));
        }

        UUID id() { return id; }
        EmailAddress email() { return email; }
        AccountStatus status() { return status; }
        EmailVerification verification() { return verification; }
    }

    static class UserRepository {
        private final Map<String, UserAccount> byCanonicalEmail = new HashMap<>();

        synchronized void register(UserAccount user) {
            String key = user.email().value();
            if (byCanonicalEmail.containsKey(key))
                throw new IllegalArgumentException("Email already registered");
            byCanonicalEmail.put(key, user);
        }

        synchronized Optional<UserAccount> findByEmail(EmailAddress email) {
            return Optional.ofNullable(byCanonicalEmail.get(email.value()));
        }

        // Demo-only email-change uniqueness handling.
        synchronized void updateEmail(UserAccount user, EmailAddress newEmail,
                                     VerificationToken token) {
            String key = newEmail.value();
            if (byCanonicalEmail.containsKey(key))
                throw new IllegalArgumentException("Email already registered");
            byCanonicalEmail.remove(user.email().value());
            user.changeEmail(newEmail, token);
            byCanonicalEmail.put(key, user);
        }
    }

    static class VerificationService {
        private static final SecureRandom RANDOM = new SecureRandom();
        private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);

        static String createRawToken() {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        }

        static VerificationToken createToken(String rawToken, Instant now) {
            return new VerificationToken(hashToken(rawToken), now.plus(TOKEN_LIFETIME));
        }
    }

    private static String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash token", e);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8),
                                   b.getBytes(StandardCharsets.UTF_8));
    }

    public static void main(String[] args) {
        UserRepository repository = new UserRepository();
        Instant now = Instant.now();

        String rawToken = VerificationService.createRawToken();
        VerificationToken token = VerificationService.createToken(rawToken, now);

        UserAccount user = new UserAccount(
                new EmailAddress("  Sarveswara@Example.com "),
                Optional.of(new PhoneNumber("+919876543210")),
                Optional.of(new PostalAddress("KLH Campus", "Hyderabad",
                        "500043", "India")),
                token);

        repository.register(user);
        System.out.println("Canonical email: " + user.email().value());
        System.out.println("Can login before verification: " + user.canLogin());

        // Verify using the raw token delivered to the user's email.
        user.verifyEmail(rawToken, Instant.now());
        System.out.println("Can login after verification: " + user.canLogin());

        user.suspend();
        System.out.println("Can login while suspended: " + user.canLogin());

        user.activate();
        System.out.println("Can login after activation: " + user.canLogin());

        user.delete();
        System.out.println("Can login after deletion: " + user.canLogin());

        // Duplicate canonical email demonstration:
        try {
            UserAccount duplicate = new UserAccount(
                    new EmailAddress("sarveswara@example.com"),
                    Optional.empty(), Optional.empty(),
                    VerificationService.createToken(
                            VerificationService.createRawToken(), Instant.now()));
            repository.register(duplicate);
            System.out.println("Duplicate registration unexpectedly succeeded");
        } catch (IllegalArgumentException ex) {
            System.out.println("Duplicate email rejected: " + ex.getMessage());
        }

        // Expiry demonstration:
        String expiredRaw = VerificationService.createRawToken();
        VerificationToken expired = new VerificationToken(
                hashToken(expiredRaw), Instant.now().minusSeconds(1));
        UserAccount expiredUser = new UserAccount(
                new EmailAddress("expired@example.com"),
                Optional.empty(), Optional.empty(), expired);
        try {
            expiredUser.verifyEmail(expiredRaw, Instant.now());
        } catch (IllegalArgumentException ex) {
            System.out.println("Expired token rejected: " + ex.getMessage());
        }
    }
}
