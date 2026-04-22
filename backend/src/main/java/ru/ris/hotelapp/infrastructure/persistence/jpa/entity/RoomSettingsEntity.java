package ru.ris.hotelapp.infrastructure.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "room_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomSettingsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false, unique = true)
    private RoomEntity room;

    @Column(name = "temperature_c", precision = 4, scale = 1)
    private java.math.BigDecimal temperatureC;

    @Column(name = "lighting_level")
    private Integer lightingLevel;

    @Column(name = "do_not_disturb", nullable = false)
    private boolean doNotDisturb;

    @Column(name = "curtains_open")
    private Boolean curtainsOpen;

    @Column(name = "fan_speed")
    private Integer fanSpeed;

    @Column(name = "last_updated_at", nullable = false)
    private Instant lastUpdatedAt;

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        lastUpdatedAt = Instant.now();
    }
}

