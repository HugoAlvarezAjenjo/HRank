package es.hugoalvarezajenjo.hrank;

import es.hugoalvarezajenjo.hrank.domain.Account;
import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.repository.LogoRepository;
import es.hugoalvarezajenjo.hrank.service.AccountService;
import es.hugoalvarezajenjo.hrank.service.HackathonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.io.ByteArrayOutputStream;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Logo uploads through the real embedded Tomcat: multipart parsing, the CSRF token inside a multipart body and the
 * upload size limit only happen there, not under MockMvc.
 */
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "server.address=127.0.0.1",
        "spring.datasource.url=jdbc:h2:mem:hrank-http;DB_CLOSE_DELAY=-1"})
class LogoUploadHttpTest {
    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");
    private static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    @LocalServerPort
    private int port;
    @Autowired
    private AccountService accountService;
    @Autowired
    private HackathonService hackathonService;
    @Autowired
    private LogoRepository logoRepository;

    private HttpClient client;
    private Hackathon hackathon;

    @BeforeEach
    void setUp() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        Account organizer = accountService.createOrganizer(email, "Ana", "ana-password-1");
        hackathon = hackathonService.create(organizer.getId(), "Upload Test", List.of("Idea"));
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
        logIn(email, "ana-password-1");
    }

    @Test
    void validLogoIsStoredThroughTheRealServer() throws Exception {
        HttpResponse<String> response = upload(png(100));

        assertThat(response.statusCode()).isEqualTo(302);
        assertThat(response.headers().firstValue("Location")).hasValueSatisfying(
                location -> assertThat(location).endsWith(hackathonPath()));
        assertThat(logoRepository.findIdsByHackathonId(hackathon.getId())).hasSize(1);
    }

    @Test
    void oversizedLogoReturnsToTheHackathonWithAnError() throws Exception {
        HttpResponse<String> response = upload(png(1_500_000));

        assertThat(response.statusCode()).isEqualTo(302);
        assertThat(response.headers().firstValue("Location")).hasValueSatisfying(
                location -> assertThat(location).endsWith(hackathonPath()));
        assertThat(get(hackathonPath()).body()).contains("1 MB");
        assertThat(logoRepository.findIdsByHackathonId(hackathon.getId())).isEmpty();
    }

    private void logIn(String email, String password) throws Exception {
        String form = "username=" + URLEncoder.encode(email, StandardCharsets.UTF_8)
                + "&password=" + password + "&_csrf=" + csrfFrom("/login");
        HttpResponse<String> response = client.send(request("/login")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form)).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.headers().firstValue("Location")).hasValueSatisfying(
                location -> assertThat(location).endsWith("/organizer"));
    }

    private HttpResponse<String> upload(byte[] file) throws Exception {
        String boundary = "hrank-" + UUID.randomUUID();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"_csrf\"\r\n\r\n"
                + csrfFrom(hackathonPath()) + "\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"logo.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(file);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return client.send(request(hackathonPath() + "/logos")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private String csrfFrom(String path) throws Exception {
        Matcher matcher = CSRF.matcher(get(path).body());
        assertThat(matcher.find()).as("CSRF token on " + path).isTrue();
        return matcher.group(1);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(request(path).header("Accept-Language", "es").GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
    }

    private String hackathonPath() {
        return "/organizer/hackathons/" + hackathon.getId();
    }

    private static byte[] png(int size) {
        byte[] data = new byte[size];
        System.arraycopy(PNG_HEADER, 0, data, 0, PNG_HEADER.length);
        return data;
    }
}
