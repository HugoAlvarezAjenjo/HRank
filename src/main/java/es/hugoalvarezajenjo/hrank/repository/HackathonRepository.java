package es.hugoalvarezajenjo.hrank.repository;

import es.hugoalvarezajenjo.hrank.domain.Hackathon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HackathonRepository extends JpaRepository<Hackathon, Long> {
    Optional<Hackathon> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsByOwnerId(Long ownerId);

    List<Hackathon> findByOwnerIdOrderByIdDesc(Long ownerId);
}
