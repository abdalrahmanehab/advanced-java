package com.pioneers.jpa.models.entities;

import java.sql.Timestamp;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import com.pioneers.jpa.errors.exceptions.LogoutException;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Persisted student account and exam information.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.models.dtos.responses.StudentResponse
 */
@Data
@Entity
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor
@Table(name = "students")
public class Student {
    private static final float PASSING_SCORE_RATIO = 0.5F;

    @Id
    @Column(length = 36, updatable = false)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", length = 31, nullable = false)
    private String fullName;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "is_login", nullable = false)
    private boolean isLoggedIn;

    @Column
    private Float score;

    @Column(name = "final_score")
    private Float finalScore;

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "is_archived")
    private Boolean isArchived;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private Address address;

    /**
     * Checks whether the score exceeds half the final score.
     *
     * @return true when the score ratio exceeds 0.5
     */
    public boolean isPassedExam() {
        return (score / finalScore) > PASSING_SCORE_RATIO;
    }

    /**
     * Marks the student as logged in.
     */
    public void login() {
        isLoggedIn = true;
    }

    /**
     * Marks the student as logged out.
     *
     * @throws LogoutException if already logged out
     */
    public void logout() {
        if (!isLoggedIn) {
            throw new LogoutException("Student not logged in");
        }

        isLoggedIn = false;
    }

    @Override
    public String toString() {
        return "Student{" +
                ", fullName='" + fullName + '\'' +
                ", age=" + age +
                ", email='" + email + '\'' +
                ", password=**********" +
                ", isLoggedIn=" + isLoggedIn +
                ", score=" + score +
                ", finalScore=" + finalScore +
                '}';
    }
}
