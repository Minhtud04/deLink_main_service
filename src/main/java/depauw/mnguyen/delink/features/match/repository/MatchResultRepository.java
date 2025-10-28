package depauw.mnguyen.delink.features.match.repository;

import depauw.mnguyen.delink.models.Match;
import depauw.mnguyen.delink.models.enums.MatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MatchResultRepository extends JpaRepository<Match, UUID> {

    /**
     * Find active match for a user (either as student or alumnus)
     */
    @Query("SELECT m FROM Match m " +
            "WHERE (m.student.id = :userId OR m.alumnus.id = :userId) " +
            "AND m.status = 'ACTIVE'")
    Optional<Match> findActiveMatchByUserId(@Param("userId") UUID userId);
}