package com.school.studentmanagement.controller;

import com.school.studentmanagement.dto.StudentMovementDTO;
import com.school.studentmanagement.entity.enums.MovementType;
import com.school.studentmanagement.service.StudentMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movements")
@RequiredArgsConstructor
public class StudentMovementController {
    
    private final StudentMovementService movementService;
    
    @PostMapping
    public ResponseEntity<StudentMovementDTO> createMovement(@Valid @RequestBody StudentMovementDTO movementDTO) {
        StudentMovementDTO createdMovement = movementService.createMovement(movementDTO);
        return new ResponseEntity<>(createdMovement, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<StudentMovementDTO> getMovementById(@PathVariable Integer id) {
        StudentMovementDTO movement = movementService.getMovementById(id);
        return ResponseEntity.ok(movement);
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentMovementDTO>> getMovementsByStudent(@PathVariable Integer studentId) {
        List<StudentMovementDTO> movements = movementService.getMovementsByStudent(studentId);
        return ResponseEntity.ok(movements);
    }
    
    @GetMapping("/date-range")
    public ResponseEntity<List<StudentMovementDTO>> getMovementsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<StudentMovementDTO> movements = movementService.getMovementsByDateRange(startDate, endDate);
        return ResponseEntity.ok(movements);
    }
    
    @GetMapping("/type/{movementType}")
    public ResponseEntity<List<StudentMovementDTO>> getMovementsByType(@PathVariable MovementType movementType) {
        List<StudentMovementDTO> movements = movementService.getMovementsByType(movementType);
        return ResponseEntity.ok(movements);
    }
    
    @GetMapping("/class/{classId}")
    public ResponseEntity<List<StudentMovementDTO>> getMovementsByClass(@PathVariable Integer classId) {
        List<StudentMovementDTO> movements = movementService.getMovementsByClass(classId);
        return ResponseEntity.ok(movements);
    }
    
    @GetMapping("/student/{studentId}/latest")
    public ResponseEntity<StudentMovementDTO> getLatestMovementByStudent(@PathVariable Integer studentId) {
        StudentMovementDTO movement = movementService.getLatestMovementByStudent(studentId);
        return ResponseEntity.ok(movement);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<StudentMovementDTO>> searchMovements(
            @RequestParam(required = false) Integer studentId,
            @RequestParam(required = false) MovementType movementType) {
        List<StudentMovementDTO> movements = movementService.searchMovements(studentId, movementType);
        return ResponseEntity.ok(movements);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovement(@PathVariable Integer id) {
        movementService.deleteMovement(id);
        return ResponseEntity.noContent().build();
    }
    
}