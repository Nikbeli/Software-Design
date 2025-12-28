package com.reservio.reservio.session.model;

import java.time.LocalDateTime;

import com.reservio.reservio.offering.model.Offering;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "sessions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "session_seq")
    @SequenceGenerator(name = "session_seq", sequenceName = "seq_session", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;
    
    @Column(nullable = false)
    private float basePrice;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offering_Id", nullable = false)
    private Offering offering;
}
