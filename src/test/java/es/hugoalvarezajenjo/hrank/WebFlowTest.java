package es.hugoalvarezajenjo.hrank;

import es.hugoalvarezajenjo.hrank.domain.Account;
import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.repository.AccountRepository;
import es.hugoalvarezajenjo.hrank.repository.LogoRepository;
import es.hugoalvarezajenjo.hrank.repository.TeamRepository;
import es.hugoalvarezajenjo.hrank.security.AccountUserDetails;
import es.hugoalvarezajenjo.hrank.security.LoginLimits;
import es.hugoalvarezajenjo.hrank.service.AccessCodes;
import es.hugoalvarezajenjo.hrank.service.AccountService;
import es.hugoalvarezajenjo.hrank.service.HackathonService;
import es.hugoalvarezajenjo.hrank.service.ScoreboardChanged;
import es.hugoalvarezajenjo.hrank.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@RecordApplicationEvents
@Transactional
class WebFlowTest {
    private static final List<String> PHASES = List.of("Idea", "Build", "Pitch");

    @Autowired
    private MockMvc mvc;
    @Autowired
    private AccountService accountService;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private HackathonService hackathonService;
    @Autowired
    private TeamService teamService;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private LogoRepository logoRepository;
    @Autowired
    private ApplicationEvents events;

    private Account organizer;
    private Account otherOrganizer;
    private Hackathon hackathon;
    private Team team;

    @BeforeEach
    void setUp() {
        organizer = accountService.createOrganizer("ana@example.com", "Ana", "ana-password-1");
        otherOrganizer = accountService.createOrganizer("bob@example.com", "Bob", "bob-password-1");
        hackathon = hackathonService.create(organizer.getId(), "Hack Test", PHASES);
        team = teamService.create(hackathon.getId(), organizer.getId(), "Los Lambdas");
    }

    @Test
    void publicSnapshotShowsTeamsWithoutAccessCodes() throws Exception {
        String json = mvc.perform(get("/api/h/{slug}", hackathon.getSlug()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(json).contains("Los Lambdas").contains("Idea");
        assertThat(json).doesNotContain(team.getAccessCode()).doesNotContain("ana@example.com");
    }

    @Test
    void scoreboardPageIsPublicAndUnknownSlugsAre404() throws Exception {
        mvc.perform(get("/h/{slug}", hackathon.getSlug()))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Security-Policy"));
        mvc.perform(get("/h/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test
    void anonymousOrganizerPagesRedirectToLogin() throws Exception {
        mvc.perform(get("/organizer")).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void anonymousTeamPanelRedirectsToJoin() throws Exception {
        mvc.perform(get("/team")).andExpect(redirectedUrlPattern("**/join"));
    }

    @Test
    void organizerCannotOpenAnotherOrganizersHackathon() throws Exception {
        mvc.perform(get("/organizer/hackathons/{id}", hackathon.getId()).with(as(otherOrganizer)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/organizer/hackathons/{id}/teams/{teamId}/delete", hackathon.getId(), team.getId())
                        .with(as(otherOrganizer)).with(csrf()))
                .andExpect(status().isNotFound());

        assertThat(teamRepository.findById(team.getId())).isPresent();
    }

    @Test
    void ownerSeesTheHackathonWithTeamCodes() throws Exception {
        mvc.perform(get("/organizer/hackathons/{id}", hackathon.getId()).with(as(organizer)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        AccessCodes.format(team.getAccessCode()))));
    }

    @Test
    void qrSheetLinksToJoinWithTheCode() throws Exception {
        mvc.perform(get("/organizer/hackathons/{id}/qr", hackathon.getId()).with(as(organizer)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<svg")));
    }

    @Test
    void joinWithQrLinkOpensTheTeamPanel() throws Exception {
        MockHttpSession session = join(AccessCodes.format(team.getAccessCode()), "10.0.0.1");

        mvc.perform(get("/team").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Los Lambdas")));
    }

    @Test
    void teamUpdatesItsOwnStatus() throws Exception {
        MockHttpSession session = join(team.getAccessCode(), "10.0.0.2");

        mvc.perform(post("/team").session(session).with(csrf())
                        .param("phaseIndex", "2").param("percentage", "40"))
                .andExpect(redirectedUrl("/team"));

        Team saved = teamRepository.findById(team.getId()).orElseThrow();
        assertThat(saved.getPhaseIndex()).isEqualTo(2);
        assertThat(saved.getPercentage()).isEqualTo(40);
    }

    @Test
    void teamCannotSetAPhaseOutsideTheList() throws Exception {
        MockHttpSession session = join(team.getAccessCode(), "10.0.0.3");

        mvc.perform(post("/team").session(session).with(csrf())
                .param("phaseIndex", "9").param("percentage", "40"));

        assertThat(teamRepository.findById(team.getId()).orElseThrow().getPhaseIndex()).isZero();
    }

    @Test
    void regeneratingTheCodeEndsTheTeamSession() throws Exception {
        MockHttpSession session = join(team.getAccessCode(), "10.0.0.4");

        teamService.regenerateCode(hackathon.getId(), organizer.getId(), team.getId());

        mvc.perform(get("/team").session(session)).andExpect(redirectedUrl("/join?expired"));
    }

    @Test
    void anExpiredTeamSessionCannotSaveStatus() throws Exception {
        MockHttpSession session = join(team.getAccessCode(), "10.0.0.8");
        teamService.regenerateCode(hackathon.getId(), organizer.getId(), team.getId());

        mvc.perform(post("/team").session(session).with(csrf()).param("phaseIndex", "1").param("percentage", "90"))
                .andExpect(redirectedUrl("/join?expired"));

        assertThat(teamRepository.findById(team.getId()).orElseThrow().getPercentage()).isZero();
    }

    @Test
    void repeatedWrongCodesBlockTheClient() throws Exception {
        for (int i = 0; i < LoginLimits.TEAM_MAX_FAILURES; i++) {
            mvc.perform(post("/join").with(csrf()).with(remoteAddr("10.0.0.5")).param("code", "WRONG"))
                    .andExpect(redirectedUrl("/join?invalid"));
        }

        mvc.perform(post("/join").with(csrf()).with(remoteAddr("10.0.0.5")).param("code", team.getAccessCode()))
                .andExpect(redirectedUrl("/join?blocked"));
    }

    @Test
    void aFewTyposFromASharedVenueIpDoNotLockOtherTeamsOut() throws Exception {
        for (int i = 0; i < 6; i++) {
            mvc.perform(post("/join").with(csrf()).with(remoteAddr("10.0.0.6")).param("code", "WRONG"));
        }

        mvc.perform(post("/join").with(csrf()).with(remoteAddr("10.0.0.6")).param("code", team.getAccessCode()))
                .andExpect(redirectedUrl("/team"));
    }

    @Test
    void organizerLoginStaysStrict() throws Exception {
        for (int i = 0; i < LoginLimits.ORGANIZER_MAX_FAILURES; i++) {
            mvc.perform(organizerLogin("wrong-password", "10.0.0.7")).andExpect(redirectedUrl("/login?error"));
        }

        mvc.perform(organizerLogin("ana-password-1", "10.0.0.7")).andExpect(redirectedUrl("/login?blocked"));
    }

    private static MockHttpServletRequestBuilder organizerLogin(String password, String ip) {
        return post("/login").with(csrf()).with(remoteAddr(ip))
                .param("username", "ana@example.com").param("password", password);
    }

    @Test
    void deletingAHackathonTellsOpenScoreboards() throws Exception {
        events.clear();

        mvc.perform(post("/organizer/hackathons/{id}/delete", hackathon.getId()).with(as(organizer)).with(csrf())
                        .param("confirm", "true"))
                .andExpect(redirectedUrl("/organizer"));

        assertThat(events.stream(ScoreboardChanged.class)).contains(new ScoreboardChanged(hackathon.getId()));
    }

    @Test
    void adminPagesAreForbiddenToOrganizers() throws Exception {
        mvc.perform(get("/admin/accounts").with(as(organizer))).andExpect(status().isForbidden());
    }

    @Test
    void postsWithoutCsrfTokenAreRejected() throws Exception {
        mvc.perform(post("/organizer/hackathons").with(as(organizer)).param("title", "Nope"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreatesAnOrganizerWhoCanLogIn() throws Exception {
        Account admin = accountRepository.findByEmail("admin@test.local").orElseThrow();

        mvc.perform(post("/admin/accounts").with(as(admin)).with(csrf())
                        .param("email", "Carla@Example.com").param("displayName", "Carla")
                        .param("password", "carla-password-1"))
                .andExpect(redirectedUrl("/admin/accounts"));

        mvc.perform(formLogin().user("carla@example.com").password("carla-password-1"))
                .andExpect(authenticated());
    }

    @Test
    void svgLogosAreRejected() throws Exception {
        MockMultipartFile svg = new MockMultipartFile("file", "logo.svg", "image/png",
                "<svg><script>alert(1)</script></svg>".getBytes(StandardCharsets.UTF_8));

        mvc.perform(multipart("/organizer/hackathons/{id}/logos", hackathon.getId()).file(svg)
                        .with(as(organizer)).with(csrf()))
                .andExpect(flash().attributeExists("error"));

        assertThat(logoRepository.findIdsByHackathonId(hackathon.getId())).isEmpty();
    }

    private MockHttpSession join(String code, String ip) throws Exception {
        return (MockHttpSession) mvc.perform(get("/join").param("code", code).with(remoteAddr(ip)))
                .andExpect(redirectedUrl("/team"))
                .andReturn().getRequest().getSession(false);
    }

    private static RequestPostProcessor as(Account account) {
        return user(new AccountUserDetails(account));
    }

    private static RequestPostProcessor remoteAddr(String ip) {
        return request -> {
            request.setRemoteAddr(ip);
            return request;
        };
    }
}
