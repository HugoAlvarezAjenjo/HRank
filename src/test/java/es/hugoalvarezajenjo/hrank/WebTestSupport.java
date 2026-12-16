package es.hugoalvarezajenjo.hrank;

import es.hugoalvarezajenjo.hrank.domain.Account;
import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.repository.AccountRepository;
import es.hugoalvarezajenjo.hrank.security.AccountUserDetails;
import es.hugoalvarezajenjo.hrank.service.AccountService;
import es.hugoalvarezajenjo.hrank.service.HackathonService;
import es.hugoalvarezajenjo.hrank.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

/** Shared setup for MockMvc tests: organizer Ana owns "Hack Test", which has the team "Los Lambdas". */
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class WebTestSupport {
    protected static final List<String> PHASES = List.of("Idea", "Build", "Pitch");
    protected static final String ORGANIZER_EMAIL = "ana@example.com";
    protected static final String ORGANIZER_PASSWORD = "ana-password-1";

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected AccountService accountService;
    @Autowired
    protected AccountRepository accountRepository;
    @Autowired
    protected HackathonService hackathonService;
    @Autowired
    protected TeamService teamService;

    protected Account organizer;
    protected Hackathon hackathon;
    protected Team team;

    @BeforeEach
    void createFixture() {
        organizer = accountService.createOrganizer(ORGANIZER_EMAIL, "Ana", ORGANIZER_PASSWORD);
        hackathon = hackathonService.create(organizer.getId(), "Hack Test", PHASES);
        team = teamService.create(hackathon.getId(), organizer.getId(), "Los Lambdas");
    }

    /** Opens a team session through the QR link, from the given client IP. */
    protected MockHttpSession join(String code, String ip) throws Exception {
        return (MockHttpSession) mvc.perform(get("/join").param("code", code).with(remoteAddr(ip)))
                .andExpect(redirectedUrl("/team"))
                .andReturn().getRequest().getSession(false);
    }

    protected Account admin() {
        return accountRepository.findByEmail("admin@test.local").orElseThrow();
    }

    protected static RequestPostProcessor as(Account account) {
        return user(new AccountUserDetails(account));
    }

    protected static RequestPostProcessor remoteAddr(String ip) {
        return request -> {
            request.setRemoteAddr(ip);
            return request;
        };
    }
}
