package com.pioneers.jpa.services.students;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pioneers.jpa.errors.exceptions.StudentException;
import com.pioneers.jpa.models.dtos.requests.StudentUpdate;
import com.pioneers.jpa.models.dtos.responses.StudentResponse;
import com.pioneers.jpa.models.entities.Student;
import com.pioneers.jpa.repositories.CacheRepository;
import com.pioneers.jpa.repositories.students.StudentRepository;
import com.pioneers.jpa.utils.mappers.StudentMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import static com.pioneers.jpa.utils.CredentialsHelper.hashPassword;
import static com.pioneers.jpa.utils.NameBuilder.buildFullName;

/**
 * Implement all services of students lifecycle operations.
 *
 * @author abdelaziz
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final CacheRepository cacheRepository;

    @Override
    public List<StudentResponse> findAllSortedByAge() throws StudentException {
        final String methodName = "findAllSortedByAge";
        final List<Student> sortedStudentsByAge = cacheRepository.getStudentsMap()
                .values()
                .stream()
                .filter(student -> Boolean.FALSE.equals(student.getIsArchived()))
                .sorted(Comparator.comparingInt(Student::getAge))
                .toList();

        log.debug("{}, Successfully fetched all students sorted by age", methodName);

        if (sortedStudentsByAge.isEmpty()) {
            log.error("{}, No students found in the DB!", methodName);
            throw new StudentException("No students found in the DB");
        }

        final List<StudentResponse> studentResponses = sortedStudentsByAge.stream()
                .map(StudentMapper::toStudentResponse)
                .toList();

        log.debug("{}, Successfully mapped the sorted students by age to studentResponses with size: [{}]",
                methodName, sortedStudentsByAge.size());

        return studentResponses;
    }

    @Override
    public StudentResponse findById(final UUID id) throws StudentException {
        final Optional<Student> optionalFoundStudent = Optional.ofNullable(cacheRepository.getStudentsMap().get(id));

        if (optionalFoundStudent.isEmpty()) {
            throw new StudentException("Student doesn't exist in the DB");
        }

        return StudentMapper.toStudentResponse(optionalFoundStudent.get());
    }

    @Override
    public StudentResponse findFirstRegisteredStudent() throws StudentException {
        final Optional<Student> optionalFoundStudent = cacheRepository.getStudentsMap()
                .values()
                .stream()
                .min(StudentServiceImpl::compareStudentsByCreatedAt);

        if (optionalFoundStudent.isEmpty()) {
            throw new StudentException("Student doesn't exist in the DB");
        }

        return StudentMapper.toStudentResponse(optionalFoundStudent.get());
    }

    private static int compareStudentsByCreatedAt(final Student source, final Student target) {
        if (source.getCreatedAt().after(target.getCreatedAt())) {
            return 1;
        } else if (source.getCreatedAt().before(target.getCreatedAt())) {
            return -1;
        } else {
            return 0;
        }
    }

    @Override
    public Collection<StudentResponse> findAllSucceeded() throws StudentException {
        final Collection<Student> succeededStudents = cacheRepository.getStudentsMap()
                .values()
                .stream()
                .filter(Student::isPassedExam)
                .toList();

        if (succeededStudents.isEmpty()) {
            throw new StudentException("No success students found in the DB");
        }

        return succeededStudents.stream()
                .map(StudentMapper::toStudentResponse)
                .toList();
    }

    @Override
    public List<StudentResponse> findAllByFullName(final String fullName) throws StudentException {
        final List<Student> succeededStudents = cacheRepository.getStudentsMap()
                .values()
                .stream()
                .filter(student -> student.getFullName().equals(fullName))
                .toList();

        if (succeededStudents.isEmpty()) {
            throw new StudentException("No success students found in the DB");
        }

        return succeededStudents.stream()
                .map(StudentMapper::toStudentResponse)
                .toList();
    }

    @Override
    public void update(final UUID id, final StudentUpdate studentUpdateRequest) throws StudentException {

        final Optional<Student> optionalFoundStudent = Optional.ofNullable(cacheRepository.getStudentsMap().get(id));

        if (optionalFoundStudent.isEmpty()) {
            throw new StudentException("Student doesn't exist in the DB");
        }

        final String updatedFullName = buildFullName(
                studentUpdateRequest.firstName(), studentUpdateRequest.secondName());
        final String updatedHashedPassword = hashPassword(studentUpdateRequest.password());

        final Student foundStudent = optionalFoundStudent.get();

        foundStudent.setFullName(updatedFullName);
        foundStudent.setPassword(updatedHashedPassword);
        foundStudent.setAge(studentUpdateRequest.age());
        foundStudent.setScore(studentUpdateRequest.score());
        foundStudent.setFinalScore(studentUpdateRequest.finalScore());

        studentRepository.update(foundStudent);
    }

    @Override
    public void deleteById(final UUID id) throws StudentException {
        final Optional<Student> optionalFoundStudent = Optional.ofNullable(cacheRepository.getStudentsMap().get(id));

        if (optionalFoundStudent.isEmpty()) {
            throw new StudentException("No success students found in the DB");
        }

        final Student foundStudent = optionalFoundStudent.get();
        foundStudent.setLoggedIn(false);
        foundStudent.setIsArchived(true);

        studentRepository.update(foundStudent);
    }

    @Override
    public void deleteAll() {
        cacheRepository.getStudentsMap()
                .values()
                .forEach(student -> {
                    student.setLoggedIn(false);
                    student.setIsArchived(true);
                });

        studentRepository.deleteAll();
    }
}
