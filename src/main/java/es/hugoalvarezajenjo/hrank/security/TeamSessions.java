package es.hugoalvarezajenjo.hrank.security;

import es.hugoalvarezajenjo.hrank.domain.Team;
import es.hugoalvarezajenjo.hrank.repository.TeamRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TeamSessions {
    private final SecurityContextRepository securityContextRepository;
    private final TeamRepository teamRepository;

    public void signIn(Team team, HttpServletRequest request, HttpServletResponse response) {
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new TeamPrincipal(team.getId(), team.getAccessCode()), null,
                List.of(new SimpleGrantedAuthority("ROLE_TEAM"))));
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    /** The team behind the session; throws if the team was deleted or its code regenerated. */
    @Transactional(readOnly = true)
    public Team require(TeamPrincipal principal) {
        return teamRepository.findById(principal.teamId())
                .filter(team -> team.getAccessCode().equals(principal.accessCode()))
                .orElseThrow(TeamSessionExpiredException::new);
    }
}
