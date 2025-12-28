package com.reservio.reservio.booking.model;

import java.time.LocalDateTime;

import com.reservio.reservio.users.entity.User;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "bookings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {
    
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "booking_seq")
    @SequenceGenerator(name = "booking_seq", sequenceName = "seq_booking", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime bookingDate;

    @Column(nullable = true)
    private float totalAmount;

    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Column(nullable = true)
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @ManyToOne()
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
