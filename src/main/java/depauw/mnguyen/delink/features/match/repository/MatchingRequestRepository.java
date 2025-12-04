package depauw.mnguyen.delink.features.match.repository;

import depauw.mnguyen.delink.models.MentorshipRequest;
import depauw.mnguyen.delink.models.enums.RequestStatus;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;


@Repository
public interface MatchingRequestRepository extends JpaRepository<@NonNull MentorshipRequest, @NonNull UUID> {
    boolean existsByStudentIdAndStatus(UUID studentId, RequestStatus status);
    List<MentorshipRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);
}