package com.school.studentmanagement.controller;

import com.school.studentmanagement.dto.StudentDTO;
import com.school.studentmanagement.entity.enums.StudentStatus;
import com.school.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    
    private final StudentService studentService;
    
    @PostMapping
    public ResponseEntity<StudentDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        StudentDTO createdStudent = studentService.createStudent(studentDTO);
        return new ResponseEntity<>(createdStudent, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(
            @PathVariable Integer id, 
            @Valid @RequestBody StudentDTO studentDTO) {
        StudentDTO updatedStudent = studentService.updateStudent(id, studentDTO);
        return ResponseEntity.ok(updatedStudent);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Integer id) {
        StudentDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }
    
    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents() {
        List<StudentDTO> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/class/{classId}")
    public ResponseEntity<List<StudentDTO>> getStudentsByClass(@PathVariable Integer classId) {
        List<StudentDTO> students = studentService.getStudentsByClass(classId);
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/current-class/{classId}")
    public ResponseEntity<List<StudentDTO>> getStudentsByCurrentClass(@PathVariable Integer classId) {
        List<StudentDTO> students = studentService.getStudentsByCurrentClass(classId);
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<StudentDTO>> searchStudentsByName(
            @RequestParam String name) {
        List<StudentDTO> students = studentService.searchStudentsByName(name);
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<StudentDTO>> getStudentsByStatus(
            @PathVariable StudentStatus status) {
        List<StudentDTO> students = studentService.getStudentsByStatus(status);
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/birth-date-range")
    public ResponseEntity<List<StudentDTO>> getStudentsByBirthDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<StudentDTO> students = studentService.getStudentsByBirthDateRange(startDate, endDate);
        return ResponseEntity.ok(students);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{studentId}/assign/{classId}")
    public ResponseEntity<StudentDTO> assignToClass(
            @PathVariable Integer studentId,
            @PathVariable Integer classId) {
        StudentDTO student = studentService.assignToClass(studentId, classId);
        return ResponseEntity.ok(student);
    }
    
    @PatchMapping("/{studentId}/remove-from-class")
    public ResponseEntity<StudentDTO> removeFromClass(@PathVariable Integer studentId) {
        StudentDTO student = studentService.removeFromClass(studentId);
        return ResponseEntity.ok(student);
    }
    
    @PatchMapping("/{studentId}/status")
    public ResponseEntity<StudentDTO> changeStatus(
            @PathVariable Integer studentId,
            @RequestParam StudentStatus status) {
        StudentDTO student = studentService.changeStatus(studentId, status);
        return ResponseEntity.ok(student);
    }
}