package ru.ris.hotelapp.infrastructure.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.ris.hotelapp.domain.model.RoomStatus;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String number;

    @Column(nullable = false)
    private Integer floor;

    @Column(nullable = false, length = 64)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RoomStatus status;

    @Column(name = "base_price", precision = 10, scale = 2)
    private java.math.BigDecimal basePrice;

    @Column(length = 512)
    private String description;
}

