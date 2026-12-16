package es.hugoalvarezajenjo.hrank.security;

import es.hugoalvarezajenjo.hrank.domain.Account;
import es.hugoalvarezajenjo.hrank.domain.Role;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

@Getter
public class AccountUserDetails extends User {
    private final Long accountId;
    private final String displayName;

    public AccountUserDetails(Account account) {
        super(account.getEmail(), account.getPasswordHash(), authorities(account.getRole()));
        this.accountId = account.getId();
        this.displayName = account.getDisplayName();
    }

    private static List<SimpleGrantedAuthority> authorities(Role role) {
        SimpleGrantedAuthority organizer = new SimpleGrantedAuthority("ROLE_ORGANIZER");
        return role == Role.ADMIN ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), organizer) : List.of(organizer);
    }
}
