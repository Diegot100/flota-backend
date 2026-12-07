package cl.transportesrapido.flota.auth.repository;

import cl.transportesrapido.flota.auth.model.RefreshToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RefreshToken r set r.revocado = true where r.usuarioId = :usuarioId and r.revocado = false")
    int revocarTodos(@Param("usuarioId") Long usuarioId);
}
