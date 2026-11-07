
package com.findora.findora.service;

import com.findora.findora.model.Student;
import com.findora.findora.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student registerStudent(String fullName, String email,
                                    String password) {

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Enter your name, email and a password of at least 8 characters."
            );
        }

        String cleanEmail = email.trim().toLowerCase();

        if (studentRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException(
                "An account with this email already exists."
            );
        }

        Student student = new Student();
        student.setFullName(fullName.trim());
        student.setEmail(cleanEmail);
        student.setPassword(passwordEncoder.encode(password));
        student.setRole("STUDENT");

        return studentRepository.save(student);
    }
}
