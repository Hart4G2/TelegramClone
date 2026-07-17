package com.example.tgserver.repository;

import com.example.tgserver.entity.Chat;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    // Найти чат, в котором участвуют оба пользователя (диалог)
    @Query("SELECT c FROM Chat c JOIN c.participants p1 JOIN c.participants p2 " +
            "WHERE p1.user.id = :user1Id AND p2.user.id = :user2Id AND SIZE(c.participants) = 2")
    Optional<Chat> findPrivateChat(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);

    @Query("SELECT c FROM Chat c JOIN c.participants p WHERE p.user.id = :userId")
    List<Chat> findAllByUserId(@Param("userId") Long userId);
}
