package es.hugoalvarezajenjo.hrank.repository;

import es.hugoalvarezajenjo.hrank.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByHackathonIdOrderByIdAsc(Long hackathonId);

    Optional<Team> findByAccessCode(String accessCode);

    boolean existsByAccessCode(String accessCode);

    @Modifying
    @Query("update Team t set t.phaseIndex = :maxIndex where t.hackathon.id = :hackathonId and t.phaseIndex > :maxIndex")
    void clampPhaseIndex(@Param("hackathonId") Long hackathonId, @Param("maxIndex") int maxIndex);

    @Modifying
    @Query("delete from Team t where t.hackathon.id = :hackathonId")
    void deleteByHackathonId(@Param("hackathonId") Long hackathonId);
}
