package com.school.studentmanagement.controller;

import com.school.studentmanagement.dto.ClassDTO;
import com.school.studentmanagement.service.ClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {
    
    private final ClassService classService;
    
    @PostMapping
    public ResponseEntity<ClassDTO> createClass(@Valid @RequestBody ClassDTO classDTO) {
        ClassDTO createdClass = classService.createClass(classDTO);
        return new ResponseEntity<>(createdClass, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ClassDTO> updateClass(
            @PathVariable Integer id, 
            @Valid @RequestBody ClassDTO classDTO) {
        ClassDTO updatedClass = classService.updateClass(id, classDTO);
        return ResponseEntity.ok(updatedClass);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ClassDTO> getClassById(@PathVariable Integer id) {
        ClassDTO classDTO = classService.getClassById(id);
        return ResponseEntity.ok(classDTO);
    }
    
    @GetMapping
    public ResponseEntity<List<ClassDTO>> getAllClasses() {
        List<ClassDTO> classes = classService.getAllClasses();
        return ResponseEntity.ok(classes);
    }
    
    @GetMapping("/teacher/{teacherName}")
    public ResponseEntity<List<ClassDTO>> getClassesByTeacher(@PathVariable String teacherName) {
        List<ClassDTO> classes = classService.getClassesByTeacher(teacherName);
        return ResponseEntity.ok(classes);
    }
    
    @GetMapping("/academic-year/{academicYear}")
    public ResponseEntity<List<ClassDTO>> getClassesByAcademicYear(@PathVariable String academicYear) {
        List<ClassDTO> classes = classService.getClassesByAcademicYear(academicYear);
        return ResponseEntity.ok(classes);
    }
    
    @GetMapping("/{id}/students-count")
    public ResponseEntity<Long> getStudentsCountInClass(@PathVariable Integer id) {
        long count = classService.getStudentsCountInClass(id);
        return ResponseEntity.ok(count);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable Integer id) {
        classService.deleteClass(id);
        return ResponseEntity.noContent().build();
    }
    
}