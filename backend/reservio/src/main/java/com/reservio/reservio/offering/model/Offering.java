package com.reservio.reservio.offering.model;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "offerings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Offering {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "offering_seq")
    @SequenceGenerator(name = "offering_seq", sequenceName = "seq_offering", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = true)
    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TypeOffering typeOffering;
}
