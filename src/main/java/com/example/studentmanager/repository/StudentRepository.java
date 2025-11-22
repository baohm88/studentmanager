package com.example.studentmanager.repository;

import com.example.studentmanager.entity.Student;
import com.example.studentmanager.entity.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    @Query("SELECT s FROM Student s WHERE " +
            "(:name IS NULL OR lower(s.name) LIKE lower(concat('%', :name, '%'))) AND " +
            "(:code IS NULL OR lower(s.code) LIKE lower(concat('%', :code, '%')))")
    List<Student> filterStudents(@Param("name") String name, @Param("code") String code);

    Optional<Student> findByCode(String code);

    @Modifying
    @Transactional
    @Query("UPDATE Student s SET s.status = :newStatus WHERE s.id IN :studentIds")
    int updateStudentsStatus(@Param("studentIds") List<Long> studentIds, @Param("newStatus") StudentStatus newStatus);
}
