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
}
