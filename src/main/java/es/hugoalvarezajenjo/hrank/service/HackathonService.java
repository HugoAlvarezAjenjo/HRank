package es.hugoalvarezajenjo.hrank.service;

import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.repository.AccountRepository;
import es.hugoalvarezajenjo.hrank.repository.HackathonRepository;
import es.hugoalvarezajenjo.hrank.repository.LogoRepository;
import es.hugoalvarezajenjo.hrank.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HackathonService {
    public static final int MAX_TITLE_LENGTH = 100;

    private final HackathonRepository hackathonRepository;
    private final AccountRepository accountRepository;
    private final TeamRepository teamRepository;
    private final LogoRepository logoRepository;
    private final ApplicationEventPublisher events;

    @Value("${hrank.default-time-zone}")
    private String defaultTimeZone;

    @Transactional(readOnly = true)
    public List<Hackathon> findOwnedBy(Long accountId) {
        return hackathonRepository.findByOwnerIdOrderByIdDesc(accountId);
    }

    /** Returns the hackathon only to its owner; anyone else gets a 404 so ids cannot be probed. */
    @Transactional(readOnly = true)
    public Hackathon getOwned(Long hackathonId, Long accountId) {
        return hackathonRepository.findById(hackathonId)
                .filter(hackathon -> hackathon.isOwnedBy(accountId))
                .orElseThrow(NotFoundException::new);
    }

    @Transactional(readOnly = true)
    public Hackathon get(Long hackathonId) {
        return hackathonRepository.findById(hackathonId).orElseThrow(NotFoundException::new);
    }

    @Transactional(readOnly = true)
    public Hackathon getBySlug(String slug) {
        return hackathonRepository.findBySlug(slug).orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Hackathon create(Long ownerId, String title, List<String> defaultPhases) {
        Hackathon hackathon = new Hackathon();
        hackathon.setTitle(validTitle(title));
        hackathon.setSlug(Slugs.unique(Slugs.fromTitle(hackathon.getTitle()), hackathonRepository::existsBySlug));
        hackathon.setTimeZone(defaultTimeZone);
        hackathon.setPhases(new ArrayList<>(defaultPhases));
        hackathon.setOwner(accountRepository.getReferenceById(ownerId));
        return hackathonRepository.save(hackathon);
    }

    @Transactional
    public void update(Long hackathonId, Long accountId, HackathonSettings settings) {
        Hackathon hackathon = getOwned(hackathonId, accountId);
        String slug = settings.slug() == null ? "" : settings.slug().strip();
        if (!Slugs.isValid(slug)) {
            throw new InvalidInputException("error.slug.invalid");
        }
        if (!slug.equals(hackathon.getSlug()) && hackathonRepository.existsBySlug(slug)) {
            throw new InvalidInputException("error.slug.taken");
        }
        List<String> phases = PhaseList.parse(settings.phases());

        hackathon.setTitle(validTitle(settings.title()));
        hackathon.setSlug(slug);
        hackathon.setEndTime(settings.endTime());
        hackathon.setTimeZone(validZone(settings.timeZone()));
        hackathon.setPhases(new ArrayList<>(phases));
        hackathonRepository.saveAndFlush(hackathon);
        teamRepository.clampPhaseIndex(hackathonId, phases.size() - 1);
        events.publishEvent(new ScoreboardChanged(hackathonId));
    }

    @Transactional
    public void delete(Long hackathonId, Long accountId) {
        Hackathon hackathon = getOwned(hackathonId, accountId);
        teamRepository.deleteByHackathonId(hackathonId);
        logoRepository.deleteByHackathonId(hackathonId);
        hackathonRepository.delete(hackathon);
    }

    private static String validTitle(String title) {
        String stripped = title == null ? "" : title.strip();
        if (stripped.isEmpty() || stripped.length() > MAX_TITLE_LENGTH) {
            throw new InvalidInputException("error.title.invalid", MAX_TITLE_LENGTH);
        }
        return stripped;
    }

    private static String validZone(String zone) {
        try {
            return ZoneId.of(zone == null ? "" : zone.strip()).getId();
        } catch (DateTimeException e) {
            throw new InvalidInputException("error.timeZone.invalid");
        }
    }
}
