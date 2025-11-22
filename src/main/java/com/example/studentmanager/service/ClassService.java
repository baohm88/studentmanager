package com.example.studentmanager.service;


import com.example.studentmanager.entity.Clazz;
import com.example.studentmanager.repository.ClassRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassService {
    private final ClassRepository classRepository;

    public ClassService(ClassRepository classRepository) {
        this.classRepository = classRepository;
    }

    public List<Clazz> findAll() {
        return classRepository.findAll();
    }
}
