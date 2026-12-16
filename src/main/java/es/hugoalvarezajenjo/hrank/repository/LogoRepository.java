package es.hugoalvarezajenjo.hrank.repository;

import es.hugoalvarezajenjo.hrank.domain.Logo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LogoRepository extends JpaRepository<Logo, Long> {
    @Query("select l.id from Logo l where l.hackathon.id = :hackathonId order by l.position, l.id")
    List<Long> findIdsByHackathonId(@Param("hackathonId") Long hackathonId);

    @Query("select coalesce(max(l.position), -1) from Logo l where l.hackathon.id = :hackathonId")
    int findMaxPosition(@Param("hackathonId") Long hackathonId);

    Optional<Logo> findByIdAndHackathonId(Long id, Long hackathonId);

    @Modifying
    @Query("delete from Logo l where l.hackathon.id = :hackathonId")
    void deleteByHackathonId(@Param("hackathonId") Long hackathonId);
}
