package depauw.mnguyen.delink.features.user.repository;

import depauw.mnguyen.delink.models.AlumniProfile;
import depauw.mnguyen.delink.models.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;


@Repository
public interface AlumniProfileRepository extends JpaRepository<AlumniProfile, UUID> {

}