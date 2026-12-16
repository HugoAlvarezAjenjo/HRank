package es.hugoalvarezajenjo.hrank.config;

import es.hugoalvarezajenjo.hrank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {
    private final AccountService accountService;

    @Value("${hrank.admin.email}")
    private String email;

    @Value("${hrank.admin.password}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        accountService.ensureAdmin(email, password);
    }
}
