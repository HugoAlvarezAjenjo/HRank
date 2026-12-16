package es.hugoalvarezajenjo.hrank.service;

import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import es.hugoalvarezajenjo.hrank.domain.Logo;
import es.hugoalvarezajenjo.hrank.repository.LogoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LogoService {
    public static final int MAX_LOGOS = 4;

    private final LogoRepository logoRepository;
    private final HackathonService hackathonService;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public List<Long> findIds(Long hackathonId) {
        return logoRepository.findIdsByHackathonId(hackathonId);
    }

    @Transactional(readOnly = true)
    public Logo get(Long hackathonId, Long logoId) {
        return logoRepository.findByIdAndHackathonId(logoId, hackathonId).orElseThrow(NotFoundException::new);
    }

    @Transactional
    public void add(Long hackathonId, Long accountId, byte[] data) {
        Hackathon hackathon = hackathonService.getOwned(hackathonId, accountId);
        if (logoRepository.findIdsByHackathonId(hackathonId).size() >= MAX_LOGOS) {
            throw new InvalidInputException("error.logo.tooMany", MAX_LOGOS);
        }
        if (data.length == 0 || data.length > Logo.MAX_BYTES) {
            throw new InvalidInputException("error.logo.tooLarge");
        }
        String contentType = ImageTypes.detect(data)
                .orElseThrow(() -> new InvalidInputException("error.logo.format"));

        Logo logo = new Logo();
        logo.setHackathon(hackathon);
        logo.setPosition(logoRepository.findMaxPosition(hackathonId) + 1);
        logo.setContentType(contentType);
        logo.setData(data);
        logoRepository.save(logo);
        events.publishEvent(new ScoreboardChanged(hackathonId));
    }

    @Transactional
    public void delete(Long hackathonId, Long accountId, Long logoId) {
        hackathonService.getOwned(hackathonId, accountId);
        logoRepository.delete(get(hackathonId, logoId));
        events.publishEvent(new ScoreboardChanged(hackathonId));
    }
}
