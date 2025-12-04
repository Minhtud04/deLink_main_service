package depauw.mnguyen.delink.features.user;

import depauw.mnguyen.delink.models.AlumniProfile;
import depauw.mnguyen.delink.models.CareerField;
import depauw.mnguyen.delink.models.StudentProfile;
import depauw.mnguyen.delink.models.User;
import depauw.mnguyen.delink.models.enums.UserRole;
import depauw.mnguyen.delink.features.user.dto.CreateAlumniProfileRequest;
import depauw.mnguyen.delink.features.user.dto.CreateStudentProfileRequest;
import depauw.mnguyen.delink.features.user.dto.ProfileResponse;
import depauw.mnguyen.delink.features.user.repository.AlumniProfileRepository;
import depauw.mnguyen.delink.features.user.repository.CareerFieldRepository;
import depauw.mnguyen.delink.features.user.repository.StudentProfileRepository;
import depauw.mnguyen.delink.features.user.repository.UserRepository;
import depauw.mnguyen.delink.utils.ErrorHandler.ErrorException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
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
        AlumniProfile profile = alumniProfileRepository.findById(user_id)
                .orElse(new AlumniProfile());
        alumniProfileMapper(profile, request, user, expertisedField);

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

        StudentProfile profile = studentProfileRepository.findById(user_id)
                .orElse(new StudentProfile());
        System.out.println("user_id | user_email: " + user_id + " "+ user.getEmail());
        var interests = updateCareerField(request.careerInterest());
        studentProfileMapper(profile, request, user, interests);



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

    private void studentProfileMapper(StudentProfile profile, CreateStudentProfileRequest request, User user, Set<CareerField> interests) {
        profile.setUser(user);                    // CRUCIAL: Set the relationship
        profile.setGradYear(request.gradYear());
        profile.setMajor(request.major());
        profile.setAboutMe(request.aboutMe());
        profile.setResumeS3Key(request.resumeUrl());
        profile.setLinkedinUrl(request.linkedinProfile());
        profile.setCareerInterests(interests);
    }

    private void alumniProfileMapper(AlumniProfile profile, CreateAlumniProfileRequest request, User user, Set<CareerField> expertisedFields) {
        profile.setUser(user);
        profile.setGradYear(request.gradYear());
        profile.setMajor(request.major());
        profile.setAboutMe(request.aboutMe());
        profile.setLinkedinUrl(request.linkedinProfile());
        profile.setCurrentCompany(request.currentCompany());
        profile.setJobTitle(request.jobTitle());
        profile.setExpertiseFields(expertisedFields);
        profile.setWillingnessToHelp(new LinkedHashSet<>(request.willingnessToHelp()));

        log.info(String.valueOf(profile.getGradYear()));
        log.info(String.valueOf(profile.getMajor()));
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
