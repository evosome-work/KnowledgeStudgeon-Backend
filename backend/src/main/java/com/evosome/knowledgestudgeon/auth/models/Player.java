package com.evosome.knowledgestudgeon.auth.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Игрок — аккаунт ребёнка: только никнейм, пароль отсутствует (доступ через токены). */
@Entity
@Table(name = "players")
@Getter
@Setter
@NoArgsConstructor
public class Player {

    @Id
    private UUID id;

    @Column(nullable = false, length = 20)
    private String nickname;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PlayerStatus status = PlayerStatus.ACTIVE;

    public static Player create(String nickname) {
        Player player = new Player();
        player.id = UUID.randomUUID();
        player.nickname = nickname;
        player.createdAt = Instant.now();
        player.status = PlayerStatus.ACTIVE;
        return player;
    }
}
