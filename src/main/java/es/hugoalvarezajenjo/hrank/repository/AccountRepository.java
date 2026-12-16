package es.hugoalvarezajenjo.hrank.repository;

import es.hugoalvarezajenjo.hrank.domain.Account;
import es.hugoalvarezajenjo.hrank.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<Account> findAllByOrderByEmailAsc();
}
