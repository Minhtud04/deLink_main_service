package depauw.mnguyen.delink.user.repository;

import depauw.mnguyen.delink.models.CareerField;
import depauw.mnguyen.delink.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface CareerFieldRepository extends JpaRepository<CareerField, UUID>{
    List<CareerField> findByNameIn(java.util.Collection<String> names);
    Optional<CareerField> findByName(String name);
    List<CareerField> saveAll(List<CareerField> careerFields);
}