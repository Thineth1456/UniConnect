package edu.uok.service;

import edu.uok.dto.UpdateJobGiverProfileRequest;
import edu.uok.dto.UpdateStudentProfileRequest;
import edu.uok.exception.ApiException;
import edu.uok.model.JobGiver;
import edu.uok.model.Student;
import edu.uok.model.User;
import edu.uok.repository.UserRepository;
import edu.uok.util.InputSanitizer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ProfileService {

    private static final int MAX_LIST_ITEMS = 30;
    private static final int MAX_ITEM_LENGTH = 50;

    private final UserRepository userRepository;

    public Student getStudent(String email){
        return findStudent(email);
    }

    public Student updateStudent(String email, UpdateStudentProfileRequest req) {
        Student student = findStudent(email);

        if (req.name() != null) student.setName(req.name().trim());
        if (req.address() != null) student.setAddress(req.address().trim());
        if (req.faculty() != null) student.setFaculty(req.faculty().trim());
        if (req.department() != null) student.setDepartment(req.department().trim());
        if (req.degree() != null) student.setDegree(req.degree().trim());
        if (req.batch() != null) student.setBatch(req.batch().trim());

        if (req.skills() != null) {
            student.setSkills(InputSanitizer.cleanList(req.skills(), "skills", MAX_LIST_ITEMS, MAX_ITEM_LENGTH));
        }
        if (req.preferredCategories() != null) {
            student.setPreferredCategories(
                    InputSanitizer.cleanList(req.preferredCategories(), "preferredCategories", MAX_LIST_ITEMS, MAX_ITEM_LENGTH));
        }
        if (req.workMode() != null) {
            student.setWorkMode(InputSanitizer.cleanWorkModes(req.workMode()));
        }

        if (req.expectedSalary() != null) student.setExpectedSalary(req.expectedSalary());
        if (req.optedOutOfMatching() != null) student.setOptedOutOfMatching(req.optedOutOfMatching());

        return userRepository.save(student);
    }

    public JobGiver getJobGiver(String email) {
        return findJobGiver(email);
    }

    public JobGiver updateJobGiver(String email, UpdateJobGiverProfileRequest req) {
        JobGiver giver = findJobGiver(email);

        if (req.name() != null) giver.setName(req.name().trim());
        if (req.address() != null) giver.setAddress(req.address().trim());
        if (req.organization() != null) giver.setOrganization(req.organization().trim());
        if (req.position() != null) giver.setPosition(req.position().trim());
        if (req.contactNumber() != null) {
            String number = req.contactNumber().trim();
            giver.setContactNumber(number.isEmpty() ? null : number); 
        }

        return userRepository.save(giver);
    }

    private Student findStudent(String email){
        User user = findUser(email);
        if (user instanceof Student student){
            return student;
        }
        throw new ApiException(HttpStatus.FORBIDDEN,"This account is not a student");
    }

    private JobGiver findJobGiver(String email) {
        User user = findUser(email);
        if (user instanceof JobGiver giver) {
            return giver;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "This account is not a job giver");
    }
    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
