package com.example.survey.repo;

import com.example.survey.domain.UserSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserSessionRepo extends JpaRepository<UserSession, UUID> {
    // SELECT ... FOR UPDATE: второй запрос с тем же refresh ждёт завершения первого
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserSession> findByRefreshToken(String refreshToken);

    @Modifying
    @Query("update UserSession s set s.status = com.example.survey.domain.SessionStatus.REVOKED "
         + "where s.username = :username")
    void revokeAll(@Param("username") String username);
}
