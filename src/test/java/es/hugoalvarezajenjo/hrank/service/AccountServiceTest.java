package es.hugoalvarezajenjo.hrank.service;

import es.hugoalvarezajenjo.hrank.domain.Role;
import es.hugoalvarezajenjo.hrank.repository.AccountRepository;
import es.hugoalvarezajenjo.hrank.repository.HackathonRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    private final AccountRepository accounts = mock(AccountRepository.class);
    private final AccountService service = new AccountService(accounts, mock(HackathonRepository.class),
            NoOpPasswordEncoder.getInstance());

    @Test
    void ensureAdminFailsFastWithoutConfiguredCredentials() {
        when(accounts.existsByRole(Role.ADMIN)).thenReturn(false);

        assertThatThrownBy(() -> service.ensureAdmin("", ""))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("HRANK_ADMIN_EMAIL");
    }

    @Test
    void ensureAdminDoesNothingWhenAnAdminExists() {
        when(accounts.existsByRole(Role.ADMIN)).thenReturn(true);

        service.ensureAdmin("", "");

        verify(accounts, never()).save(any());
    }

    @Test
    void shortPasswordsAreRejected() {
        assertThatThrownBy(() -> service.createOrganizer("a@b.c", "A", "short"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("error.password.tooShort");
    }

    @Test
    void emailsLongerThanTheStandardLimitAreRejected() {
        String email = "a".repeat(250) + "@b.cd";

        assertThatThrownBy(() -> service.createOrganizer(email, "Ana", "ana-password-1"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("error.account.invalidEmail");
    }

    @Test
    void longDisplayNamesAreRejected() {
        String name = "x".repeat(AccountService.MAX_NAME_LENGTH + 1);

        assertThatThrownBy(() -> service.createOrganizer("ana@example.com", name, "ana-password-1"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("error.account.invalidName");
    }
}
