package ru.ris.hotelapp.infrastructure.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.ris.hotelapp.domain.model.ServiceCategory;

@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 1024)
    private String description;

    /** Развёрнутое описание для страницы услуги (каталог). */
    @Column(name = "long_description", columnDefinition = "TEXT")
    private String longDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private ServiceCategory category;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal basePrice;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "available_from")
    private java.time.LocalTime availableFrom;

    @Column(name = "available_to")
    private java.time.LocalTime availableTo;
}

