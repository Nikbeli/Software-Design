package com.reservio.reservio.ticket.model;

import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.session.model.Session;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "tickets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ticket_seq")
    @SequenceGenerator(name = "ticket_seq", sequenceName = "seq_ticket", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private float price;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Column(nullable = false)
    private String seatsRow;
    
    @Column(nullable = false)
    private String seatsNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bookingId")
    private Booking booking;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sessionId")
    private Session session;
}
