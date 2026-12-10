package com.pioneers.jpa;

import java.util.Comparator;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import com.pioneers.jpa.models.dtos.requests.StudentLogin;
import com.pioneers.jpa.models.entities.Address;
import com.pioneers.jpa.models.entities.Student;
import com.pioneers.jpa.repositories.CacheRepository;
import com.pioneers.jpa.repositories.students.StudentRepository;
import com.pioneers.jpa.services.students.AuthStudentService;

import static com.pioneers.jpa.utils.CredentialsHelper.hashPassword;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "spring.main.lazy-initialization=false",
        "spring.datasource.url=jdbc:h2:mem:jpa-tests;MODE=PostgreSQL;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.liquibase.enabled=false",
        "spring.jpa.open-in-view=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class JpaApplicationTests {
    private static final int REGISTERED_STUDENT_AGE = 23;
    private static final int OLDER_STUDENT_AGE = 24;
    private static final int YOUNGER_STUDENT_AGE = 19;
    private static final int STUDENT_WITHOUT_ADDRESS_AGE = 21;
    private static final int ARCHIVED_STUDENT_AGE = 18;
    private static final int CACHED_AUTH_STUDENT_AGE = 22;
    private static final int BUILDING_NUMBER = 100;
    private static final int APARTMENT_NUMBER = 3;
    private static final int ACTIVE_STUDENT_COUNT = 3;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CacheRepository cacheRepository;

    @Autowired
    private AuthStudentService authStudentService;

    @Autowired
    private Validator validator;

    private static Student student(String fullName, int age, String email) {
        return Student.builder()
                .fullName(fullName)
                .age(age)
                .email(email)
                .password("test-password")
                .isArchived(false)
                .build();
    }

    private static Address address() {
        return Address.builder()
                .country("Egypt")
                .governance("Cairo")
                .city("New Cairo")
                .street("Repository test street")
                .buildingNumber(BUILDING_NUMBER)
                .floorNumber(2)
                .apartmentNumber(APARTMENT_NUMBER)
                .build();
    }

    @AfterEach
    void clearCache() {
        cacheRepository.getStudentsMap().clear();
    }

    @Test
    @Sql(statements = "DELETE FROM students WHERE email = 'abdelaziz.said@techpionershub.com'",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void registerStudentPersistsStudentAndAddressWithoutAnExistingTransaction() throws Exception {
        mockMvc.perform(post("/jpa/auth/signup").contextPath("/jpa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Abdelaziz",
                                    "secondName": "Said",
                                    "age": 23,
                                    "email": "abdelaziz.said@techpionershub.com",
                                    "password": "P@ssw0rd123",
                                    "addressRequest": {
                                        "country": "Arab Republic of Egypt",
                                        "governance": "Cairo",
                                        "city": "Fifth Setllement",
                                        "street": "Mohamed Nagib",
                                        "buildingNumber": 100,
                                        "floor": 1,
                                        "apartmentNumber": 1
                                    }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Successfully registered student with email: abdelaziz.said@techpionershub.com"));

        Student registeredStudent = entityManager.createQuery(
                        "SELECT s FROM Student s WHERE s.email = :email", Student.class)
                .setParameter("email", "abdelaziz.said@techpionershub.com")
                .getSingleResult();

        assertThat(registeredStudent.getId()).isNotNull();
        assertThat(registeredStudent.getFullName()).isEqualTo("Abdelaziz Said");
        assertThat(registeredStudent.getAge()).isEqualTo(REGISTERED_STUDENT_AGE);
        assertThat(registeredStudent.getPassword()).isEqualTo(hashPassword("P@ssw0rd123"));
        assertThat(registeredStudent.isLoggedIn()).isFalse();
        assertThat(registeredStudent.getIsArchived()).isFalse();
        assertThat(studentRepository.findByEmailAndIsArchivedIsFalse(registeredStudent.getEmail())).isPresent();
        assertThat(studentRepository.findById(registeredStudent.getId())).isPresent();

        Address registeredAddress = entityManager.createQuery(
                        "SELECT a FROM Student s JOIN s.address a WHERE s.id = :id", Address.class)
                .setParameter("id", registeredStudent.getId())
                .getSingleResult();

        assertThat(registeredAddress.getId()).isNotNull();
        assertThat(registeredAddress.getCountry()).isEqualTo("Arab Republic of Egypt");
        assertThat(registeredAddress.getGovernance()).isEqualTo("Cairo");
        assertThat(registeredAddress.getCity()).isEqualTo("Fifth Setllement");
        assertThat(registeredAddress.getStreet()).isEqualTo("Mohamed Nagib");
        assertThat(registeredAddress.getBuildingNumber()).isEqualTo(BUILDING_NUMBER);
        assertThat(registeredAddress.getFloorNumber()).isEqualTo(1);
        assertThat(registeredAddress.getApartmentNumber()).isEqualTo(1);

        assertThat(cacheRepository.getStudentsMap()).containsKey(registeredStudent.getId());
        mockMvc.perform(get("/jpa/student/findAll").contextPath("/jpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value(registeredStudent.getEmail()))
                .andExpect(jsonPath("$[0].optionalAddressResponse.city").value("Fifth Setllement"));
    }

    /*@Test
    @Transactional
    void findAllStudentsReturnsStudentsSortedByAge() throws Exception {
        entityManager.persist(student("Older Student", OLDER_STUDENT_AGE, "older@example.com"));
        entityManager.persist(student("Younger Student", YOUNGER_STUDENT_AGE, "younger@example.com"));
        entityManager.flush();
        entityManager.createNativeQuery("""
                        INSERT INTO students (id, full_name, age, email, password, is_login)
                        VALUES (:id, 'No Scores Student', 21, 'no-scores@example.com', 'test-password', false)
                        """)
                .setParameter("id", UUID.randomUUID())
                .executeUpdate();
        entityManager.clear();

        mockMvc.perform(get("/jpa/student/findAll").contextPath("/jpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(ACTIVE_STUDENT_COUNT))
                .andExpect(jsonPath("$[0].fullName").value("Younger Student"))
                .andExpect(jsonPath("$[0].age").value(YOUNGER_STUDENT_AGE))
                .andExpect(jsonPath("$[0].email").value("younger@example.com"))
                .andExpect(jsonPath("$[1].fullName").value("No Scores Student"))
                .andExpect(jsonPath("$[1].age").value(STUDENT_WITHOUT_ADDRESS_AGE))
                .andExpect(jsonPath("$[2].age").value(OLDER_STUDENT_AGE));
    }*/

    @Test
    @Sql(statements = {
            "DELETE FROM students WHERE email IN ('older-address@example.com', 'younger-address@example.com', "
                    + "'no-address@example.com', 'archived-address@example.com')",
            "DELETE FROM addresses WHERE street = 'Repository test street'"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void findAllSortedByAgeFetchesAddressesForDetachedStudents() throws Exception {
        Student olderStudent = student("Older Student", OLDER_STUDENT_AGE, "older-address@example.com");
        olderStudent.setAddress(address());
        Student youngerStudent = student("Younger Student", YOUNGER_STUDENT_AGE, "younger-address@example.com");
        youngerStudent.setAddress(address());
        Student studentWithoutAddress = student(
                "No Address Student", STUDENT_WITHOUT_ADDRESS_AGE, "no-address@example.com");
        Student archivedStudent = student("Archived Student", ARCHIVED_STUDENT_AGE, "archived-address@example.com");
        archivedStudent.setIsArchived(true);

        studentRepository.save(olderStudent);
        studentRepository.save(youngerStudent);
        studentRepository.save(studentWithoutAddress);
        studentRepository.save(archivedStudent);

        // No test transaction or Open EntityManager in View: cached addresses must be loaded.
        cacheRepository.loadStudents();
        List<Student> students = cacheRepository.getStudentsMap().values().stream()
                .sorted(Comparator.comparingInt(Student::getAge))
                .toList();

        assertThat(students).extracting(Student::getEmail).containsExactly(
                "younger-address@example.com", "no-address@example.com", "older-address@example.com");
        assertThat(students.get(1).getAddress()).isNull();

        for (Student student : List.of(students.get(0), students.get(2))) {
            assertThat(Persistence.getPersistenceUtil().isLoaded(student, "address")).isTrue();
            Address address = student.getAddress();
            assertThat(address.getId()).isNotNull();
            assertThat(address.getCountry()).isEqualTo("Egypt");
            assertThat(address.getGovernance()).isEqualTo("Cairo");
            assertThat(address.getCity()).isEqualTo("New Cairo");
            assertThat(address.getStreet()).isEqualTo("Repository test street");
            assertThat(address.getBuildingNumber()).isEqualTo(BUILDING_NUMBER);
            assertThat(address.getFloorNumber()).isEqualTo(2);
            assertThat(address.getApartmentNumber()).isEqualTo(APARTMENT_NUMBER);
        }

        mockMvc.perform(get("/jpa/student/findAll").contextPath("/jpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(ACTIVE_STUDENT_COUNT))
                .andExpect(jsonPath("$[0].age").value(YOUNGER_STUDENT_AGE))
                .andExpect(jsonPath("$[0].optionalAddressResponse.city").value("New Cairo"))
                .andExpect(jsonPath("$[1].age").value(STUDENT_WITHOUT_ADDRESS_AGE))
                .andExpect(jsonPath("$[1].optionalAddressResponse").isEmpty())
                .andExpect(jsonPath("$[2].age").value(OLDER_STUDENT_AGE));

        // Also exclude a student archived after the cache was populated.
        students.get(0).setIsArchived(true);
        mockMvc.perform(get("/jpa/student/findAll").contextPath("/jpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].age").value(STUDENT_WITHOUT_ADDRESS_AGE))
                .andExpect(jsonPath("$[1].age").value(OLDER_STUDENT_AGE));
    }

    @Test
    @Sql(statements = {
            "DELETE FROM students WHERE email = 'cached-auth@example.com'",
            "DELETE FROM addresses WHERE street = 'Repository test street'"
    }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void loginAndLogoutKeepCachedAddressesUsableAfterTheirRepositoryCalls() throws Exception {
        Student student = student("Cached Auth Student", CACHED_AUTH_STUDENT_AGE, "cached-auth@example.com");
        student.setPassword(hashPassword("P@ssw0rd123"));
        student.setAddress(address());
        Student savedStudent = studentRepository.save(student);

        // Invoke outside a web request so no request persistence context can hide lazy loading.
        authStudentService.login(new StudentLogin(student.getEmail(), "P@ssw0rd123"));
        Student loggedInStudent = cacheRepository.getStudentsMap().get(savedStudent.getId());
        assertThat(loggedInStudent.isLoggedIn()).isTrue();
        assertThat(Persistence.getPersistenceUtil().isLoaded(loggedInStudent, "address")).isTrue();
        mockMvc.perform(get("/jpa/student/findAll").contextPath("/jpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].optionalAddressResponse.city").value("New Cairo"));

        authStudentService.logout(student.getEmail());
        Student loggedOutStudent = cacheRepository.getStudentsMap().get(savedStudent.getId());
        assertThat(loggedOutStudent.isLoggedIn()).isFalse();
        assertThat(Persistence.getPersistenceUtil().isLoaded(loggedOutStudent, "address")).isTrue();
        mockMvc.perform(get("/jpa/student/findAll").contextPath("/jpa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].optionalAddressResponse.city").value("New Cairo"));
    }

    @Test
    void validationProviderEnforcesConstraints() {
        assertThat(validator.validate(new ValidationProbe(""))).hasSize(1);
        assertThat(validator.validate(new ValidationProbe("valid"))).isEmpty();
    }

    private record ValidationProbe(@NotBlank String value) {
    }
}
