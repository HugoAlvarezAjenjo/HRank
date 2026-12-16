package es.hugoalvarezajenjo.hrank.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Hackathon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String title;

    private LocalDateTime endTime;

    @Column(nullable = false)
    private String timeZone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account owner;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "hackathon_phase")
    @OrderColumn(name = "position")
    @Column(name = "name", nullable = false)
    private List<String> phases = new ArrayList<>();

    public Instant endsAt() {
        return endTime == null ? null : endTime.atZone(ZoneId.of(timeZone)).toInstant();
    }

    public boolean isOwnedBy(Long accountId) {
        return owner.getId().equals(accountId);
    }
}
