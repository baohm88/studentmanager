package com.example.studentmanager.repository;

import com.example.studentmanager.entity.Clazz;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassRepository extends JpaRepository<Clazz, Long> {
}
