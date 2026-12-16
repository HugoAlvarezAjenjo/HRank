package es.hugoalvarezajenjo.hrank.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Hackathon hackathon;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String accessCode;

    private int phaseIndex;

    private int percentage;

    private Instant updatedAt;
}
