package com.pioneers.jpa.repositories;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import com.pioneers.jpa.models.entities.Student;
import com.pioneers.jpa.repositories.students.StudentRepository;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Stores active student entities in an in-memory cache.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.repositories.students.StudentRepository
 */
@Slf4j
@Repository
@Lazy(false)
@RequiredArgsConstructor
public class CacheRepository {

    @Getter
    private final Map<UUID, Student> studentsMap = new ConcurrentHashMap<>();

    private final StudentRepository studentRepository;

    /**
     * Loads active students into the cache.
     */
    public void loadStudents() {
        // Cached entities outlive the repository session, so fetch their addresses up front.
        studentRepository.findAllByIsArchivedIsFalse()
                .forEach(student -> studentsMap.put(student.getId(), student));

        log.info("Successfully loaded all students from the DB into the cache with size: [{}]", studentsMap.size());
    }

    /**
     * Adds or replaces a student in the cache.
     *
     * @param student student to cache
     */
    public void saveOrUpdateStudentIntoCache(final Student student) {
        studentsMap.put(student.getId(), student);
        log.info("Added/Updated [{}] to the cache", student.getFullName());
    }

    /**
     * Populates the cache after bean construction.
     */
    @PostConstruct
    public void init() {
        loadStudents();
    }

    /**
     * Clears the cache before bean destruction.
     */
    @PreDestroy
    public void destroy() {
        studentsMap.clear();
    }
}
