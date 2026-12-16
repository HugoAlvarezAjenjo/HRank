package es.hugoalvarezajenjo.hrank;

import es.hugoalvarezajenjo.hrank.controller.view.Flash;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Renders every page and checks the shared layout and components ended up in the HTML. */
class PageRenderingTest extends WebTestSupport {

    @Test
    void dashboardUsesTheBaseLayoutAndCards() throws Exception {
        String html = render(get("/organizer").with(as(organizer)));

        assertThat(html).contains("<title>Mis hackathons · HRank</title>", "class=\"topbar\"", "/css/app.css");
        assertThat(html).contains("<a class=\"nav-link active\" href=\"/organizer\" aria-current=\"page\">Mis hackathons</a>");
        assertThat(html).contains("<span class=\"avatar\" aria-hidden=\"true\">A</span>", "<span class=\"user-name\">Ana</span>");
        assertThat(count(html, "nav-link active")).isEqualTo(1);
        assertThat(html).doesNotContain("Cuentas");
        assertThat(html).contains("<h2>Nueva hackathon</h2>", "Hack Test");
        assertThat(count(html, "class=\"card\"")).isEqualTo(2);
        assertThat(html).contains("name=\"title\"", "maxlength=\"100\"", "required=\"required\"");
        assertThat(html).contains("name=\"_csrf\"");
        assertThat(html).doesNotContain("layout:", "th:");
    }

    @Test
    void entryPagesUseTheCenteredLayoutAndShowAlertsOnlyWhenAsked() throws Exception {
        String index = render(get("/"));
        String invalid = render(get("/join").param("invalid", ""));

        assertThat(index).contains("class=\"center\"", "<title>Acceso de equipos · HRank</title>");
        assertThat(index).doesNotContain("class=\"alert");
        assertThat(count(index, "<button")).isEqualTo(1);
        assertThat(invalid).contains("class=\"alert error\"", "Código no válido");
        assertThat(render(get("/login").param("error", ""))).contains("class=\"alert error\"", "autocomplete=\"username\"");
    }

    @Test
    void hackathonPageRendersEveryCardAndTeamActions() throws Exception {
        String html = render(get("/organizer/hackathons/{id}", hackathon.getId()).with(as(organizer)));

        assertThat(count(html, "class=\"card")).isEqualTo(4);
        assertThat(count(html, "<button")).isEqualTo(8);
        assertThat(html).contains("id=\"teams\"", "class=\"card danger-zone\"", "target=\"_blank\"");
        assertThat(html).contains("value=\"Hack Test\"", "list=\"time-zones\"", "pattern=\"[a-z0-9]+(-[a-z0-9]+)*\"");
        assertThat(html).contains("Idea\nBuild\nPitch</textarea>", "Los Lambdas");
        assertThat(html).contains("data-confirm=\"El código actual", "class=\"link danger\"");
        assertThat(html).doesNotContain("data-confirm=\"\"", "layout:", "th:");
    }

    @Test
    void adminAndPasswordPagesRender() throws Exception {
        String accounts = render(get("/admin/accounts").with(as(admin())));
        String password = render(get("/account/password").with(as(organizer)));

        assertThat(accounts).contains(ORGANIZER_EMAIL, "minlength=\"10\"", "admin/accounts/" + organizer.getId() + "/delete");
        assertThat(accounts).contains("<a class=\"nav-link active\" href=\"/admin/accounts\" aria-current=\"page\">Cuentas</a>");
        assertThat(count(accounts, "/delete")).isEqualTo(1);
        assertThat(password).contains("<div class=\"narrow-column\">", "name=\"confirmPassword\"");
    }

    @Test
    void teamPanelScoreboardAndQrSheetRender() throws Exception {
        MockHttpSession session = join(team.getAccessCode(), "10.0.1.1");

        assertThat(render(get("/team").session(session))).contains("Los Lambdas", "type=\"range\"", "action=\"/logout\"");
        assertThat(render(get("/h/{slug}", hackathon.getSlug())))
                .contains("id=\"scoreboard\"", "data-slug=\"" + hackathon.getSlug() + "\"", "/js/scoreboard.js")
                .contains("data-gone=\"Esta hackathon ya no está disponible")
                .doesNotContain("class=\"topbar\"");
        assertThat(render(get("/organizer/hackathons/{id}/qr", hackathon.getId())
                .with(as(organizer)))).contains("<svg", "data-print");
    }

    @Test
    void flashMessagesRenderThroughTheAlertComponent() throws Exception {
        String html = render(get("/organizer").with(as(organizer))
                .flashAttr("error", new Flash("error.title.invalid", new Object[]{100})));

        assertThat(html).contains("<p class=\"alert error\">El título es obligatorio y tiene como máximo 100 caracteres.</p>");
        assertThat(html).doesNotContain("alert notice");
    }

    private String render(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.locale(Locale.forLanguageTag("es")).accept(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private static int count(String text, String needle) {
        int count = 0;
        for (int i = text.indexOf(needle); i >= 0; i = text.indexOf(needle, i + 1)) {
            count++;
        }
        return count;
    }
}
