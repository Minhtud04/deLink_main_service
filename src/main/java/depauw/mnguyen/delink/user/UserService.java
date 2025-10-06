package depauw.mnguyen.delink.user;

import depauw.mnguyen.delink.models.AlumniProfile;
import depauw.mnguyen.delink.models.CareerField;
import depauw.mnguyen.delink.models.StudentProfile;
import depauw.mnguyen.delink.models.User;
import depauw.mnguyen.delink.models.enums.UserRole;
import depauw.mnguyen.delink.user.dto.CreateAlumniProfileRequest;
import depauw.mnguyen.delink.user.dto.CreateStudentProfileRequest;
import depauw.mnguyen.delink.user.dto.ProfileResponse;
import depauw.mnguyen.delink.user.repository.AlumniProfileRepository;
import depauw.mnguyen.delink.user.repository.CareerFieldRepository;
import depauw.mnguyen.delink.user.repository.StudentProfileRepository;
import depauw.mnguyen.delink.user.repository.UserRepository;
import depauw.mnguyen.delink.utils.ErrorHandler.ErrorException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService {
    UserRepository userRepository;
    CareerFieldRepository careerFieldRepository;
    StudentProfileRepository studentProfileRepository;
    AlumniProfileRepository alumniProfileRepository;

    public UserService(UserRepository userRepository, CareerFieldRepository careerFieldRepository,  StudentProfileRepository studentProfile, AlumniProfileRepository alumniProfile) {
        this.userRepository = userRepository;
        this.careerFieldRepository = careerFieldRepository;
        this.studentProfileRepository = studentProfile;
        this.alumniProfileRepository = alumniProfile;
    }

    @Transactional
    public boolean upsertAlumniProfile(UUID user_id, CreateAlumniProfileRequest request){
        var user = userRepository.findById(user_id)
                .orElseThrow(() -> new ErrorException.ResourceNotFound("User not found: id=" + user_id));
        if (UserRole.ALUMNI != user.getRole()) {
            throw new ErrorException.Unauthorization("Forbidden: role=" + user.getRole() + " requires ALUMNI");
        }

        var expertisedField = updateCareerField(request.fieldOfExpertise());
        var profile = alumniProfileMapper(request, user, expertisedField);

        profile.setUser(user);               // explicit @MapsId link
        user.setAlumniProfile(profile);
        alumniProfileRepository.save(profile);

        return true;
    }

    @Transactional
    public boolean  upsertStudentProfile(UUID user_id, CreateStudentProfileRequest request){
        var user = userRepository.findById(user_id)
                .orElseThrow(() -> new ErrorException.ResourceNotFound("User not found: id=" + user_id));
        if (UserRole.STUDENT != user.getRole()) {
            throw new ErrorException.Unauthorization("Forbidden: role=" + user.getRole() + " requires STUDENT role");
        }

        var interests = updateCareerField(request.careerInterest());
        var profile = studentProfileMapper(request, user, interests);

        profile.setUser(user);               // explicit @MapsId link
        user.setStudentProfile(profile);
        studentProfileRepository.save(profile);

        return true;
    }


    public ProfileResponse getProfileForUser(UUID user_id){
        User user = userRepository.findById(user_id)
                .orElseThrow(() -> new ErrorException.ResourceNotFound("User not found: id=" + user_id));

        if (user.getRole() == UserRole.STUDENT) {
            StudentProfile sp = studentProfileRepository.findById(user.getId())
                    .orElseThrow(() -> new ErrorException.ResourceNotFound("Student profile not found for user: " + user_id));
            return ProfileResponse.fromStudent(user, sp);
        } else if (user.getRole() == UserRole.ALUMNI) {
            AlumniProfile ap = alumniProfileRepository.findById(user.getId())
                    .orElseThrow(() -> new ErrorException.ResourceNotFound("Alumni profile not found for user: " + user_id));
            return ProfileResponse.fromAlumni(user, ap);
        } else {
            throw new ErrorException.ResourceNotFound("Unsupported role: " + user.getRole());
        }
    }

    //---- Helper function:
    private StudentProfile studentProfileMapper(CreateStudentProfileRequest request, User user, Set<CareerField> interests) {
        return new StudentProfile(
                user.getId(),
                user,
                request.gradYear(),
                request.major(),
                request.aboutMe(),
                request.resumeUrl(),
                request.linkedinProfile(),
                interests
        );
    }

    private AlumniProfile alumniProfileMapper(CreateAlumniProfileRequest request, User user, Set<CareerField> expertisedFields) {
        return new AlumniProfile(
                user.getId(),
                user,
                request.gradYear(),
                request.major(),
                request.aboutMe(),
                request.linkedinProfile(),
                request.currentCompany(),
                request.jobTitle(),
                expertisedFields,
                new LinkedHashSet<>(request.willingnessToHelp())
        );
    }

    private Set<CareerField> updateCareerField(List<String> requestedCareerFields) {
        if (requestedCareerFields == null || requestedCareerFields.isEmpty()) {                       // Null case
            return Collections.emptySet();
        }
        Set<String> names = requestedCareerFields.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(s -> s.trim())
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
        if (names.isEmpty()) return Collections.emptySet();                               //Null case 2

        var existing = careerFieldRepository.findByNameIn(names);
        Map<String, CareerField> byName = new HashMap<>(Math.max(16, existing.size() * 2));
        for (CareerField cf : existing) byName.put(cf.getName(), cf);

        List<CareerField> missing = new ArrayList<>();
        for (String n : names) {
            if (!byName.containsKey(n)) {
                CareerField cf = new CareerField(); // no-arg ctor
                cf.setName(n);
                missing.add(cf);
            }
        }

        if (!missing.isEmpty()) {
            try {
                List<CareerField> saved = careerFieldRepository.saveAll(missing);
                for (CareerField cf : saved) byName.put(cf.getName(), cf);
            } catch (org.springframework.dao.DataIntegrityViolationException e) {
                byName.clear();
                for (CareerField cf : careerFieldRepository.findByNameIn(names)) {
                    byName.put(cf.getName(), cf);
                }
            }
        }

        LinkedHashSet<CareerField> resolved = new LinkedHashSet<>();
        for (String n : names) {
            CareerField cf = byName.get(n);
            if (cf != null) resolved.add(cf);
        }

        return resolved;
    }
}
