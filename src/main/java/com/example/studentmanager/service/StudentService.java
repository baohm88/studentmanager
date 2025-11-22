package com.example.studentmanager.service;

import com.example.studentmanager.entity.Student;
import com.example.studentmanager.entity.StudentStatus;
import com.example.studentmanager.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> findAllStudents(String name, String code) {
        if ((name != null && !name.isEmpty()) || (code != null && !code.isEmpty())) {
            return studentRepository.filterStudents(name, code);
        }
        return studentRepository.findAll();
    }

    @Transactional
    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    @Transactional
    public int updateStatuses(List<Long> studentIds, StudentStatus newStatus) {
        return studentRepository.updateStudentsStatus(studentIds, newStatus);
    }

    public boolean isCodeUnique(String code) {
        return studentRepository.findByCode(code).isEmpty();
    }
}