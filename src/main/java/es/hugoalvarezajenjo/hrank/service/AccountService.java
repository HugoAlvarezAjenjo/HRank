package es.hugoalvarezajenjo.hrank.service;

import es.hugoalvarezajenjo.hrank.domain.Account;
import es.hugoalvarezajenjo.hrank.domain.Role;
import es.hugoalvarezajenjo.hrank.repository.AccountRepository;
import es.hugoalvarezajenjo.hrank.repository.HackathonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AccountService {
    public static final int MIN_PASSWORD_LENGTH = 10;
    public static final int MAX_NAME_LENGTH = 100;
    static final int MAX_EMAIL_LENGTH = 254;

    private final AccountRepository accountRepository;
    private final HackathonRepository hackathonRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return accountRepository.findAllByOrderByEmailAsc();
    }

    @Transactional
    public Account createOrganizer(String email, String displayName, String rawPassword) {
        return create(email, displayName, rawPassword, Role.ORGANIZER);
    }

    /** Creates the first admin from configuration. Without an admin nobody could create accounts, so it fails fast. */
    @Transactional
    public void ensureAdmin(String email, String rawPassword) {
        if (accountRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalStateException(
                    "No admin account exists. Set HRANK_ADMIN_EMAIL and HRANK_ADMIN_PASSWORD to create it.");
        }
        create(email, "Admin", rawPassword, Role.ADMIN);
    }

    @Transactional
    public void delete(Long accountId, Long currentAccountId) {
        if (accountId.equals(currentAccountId)) {
            throw new InvalidInputException("error.account.deleteSelf");
        }
        Account account = accountRepository.findById(accountId).orElseThrow(NotFoundException::new);
        if (account.getRole() == Role.ADMIN) {
            throw new InvalidInputException("error.account.deleteAdmin");
        }
        if (hackathonRepository.existsByOwnerId(accountId)) {
            throw new InvalidInputException("error.account.hasHackathons");
        }
        accountRepository.delete(account);
    }

    @Transactional
    public void changePassword(Long accountId, String currentPassword, String newPassword) {
        Account account = accountRepository.findById(accountId).orElseThrow(NotFoundException::new);
        if (!passwordEncoder.matches(currentPassword, account.getPasswordHash())) {
            throw new InvalidInputException("error.password.wrongCurrent");
        }
        account.setPasswordHash(encodeValid(newPassword));
    }

    private Account create(String email, String displayName, String rawPassword, Role role) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail.length() > MAX_EMAIL_LENGTH || !normalizedEmail.matches("[^@\\s]+@[^@\\s]+")) {
            throw new InvalidInputException("error.account.invalidEmail");
        }
        if (accountRepository.existsByEmail(normalizedEmail)) {
            throw new InvalidInputException("error.account.duplicateEmail");
        }
        if (displayName == null || displayName.isBlank() || displayName.strip().length() > MAX_NAME_LENGTH) {
            throw new InvalidInputException("error.account.invalidName", MAX_NAME_LENGTH);
        }
        Account account = new Account();
        account.setEmail(normalizedEmail);
        account.setDisplayName(displayName.strip());
        account.setPasswordHash(encodeValid(rawPassword));
        account.setRole(role);
        return accountRepository.save(account);
    }

    private String encodeValid(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidInputException("error.password.tooShort", MIN_PASSWORD_LENGTH);
        }
        return passwordEncoder.encode(rawPassword);
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }
}
