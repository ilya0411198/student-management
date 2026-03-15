package com.school.studentmanagement.service;

import com.school.studentmanagement.dto.StudentMovementDTO;
import com.school.studentmanagement.entity.*;
import com.school.studentmanagement.entity.enums.MovementType;
import com.school.studentmanagement.exception.ResourceNotFoundException;
import com.school.studentmanagement.repository.ClassRepository;
import com.school.studentmanagement.repository.StudentRepository;
import com.school.studentmanagement.repository.StudentMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentMovementService {
    
    private final StudentMovementRepository movementRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    
    @Transactional
    public StudentMovementDTO createMovement(StudentMovementDTO movementDTO) {
        Student student = studentRepository.findById(movementDTO.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Student not found with id: " + movementDTO.getStudentId()));
        
        SchoolClass toClass = classRepository.findById(movementDTO.getToClassId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Target class not found with id: " + movementDTO.getToClassId()));
        
        SchoolClass fromClass = null;
        if (movementDTO.getFromClassId() != null) {
            fromClass = classRepository.findById(movementDTO.getFromClassId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Source class not found with id: " + movementDTO.getFromClassId()));
        }
        
        StudentMovement movement = new StudentMovement();
        movement.setStudent(student);
        movement.setFromClass(fromClass);
        movement.setToClass(toClass);
        movement.setMovementDate(movementDTO.getMovementDate());
        movement.setMovementType(movementDTO.getMovementType());
        movement.setReason(movementDTO.getReason());
        movement.setCreatedBy("system");
        
        // Обновляем текущий класс ученика в зависимости от типа движения
        if (movementDTO.getMovementType() == MovementType.зачисление ||
            movementDTO.getMovementType() == MovementType.перевод) {
            student.setCurrentClass(toClass);
            studentRepository.save(student);
        } else if (movementDTO.getMovementType() == MovementType.выбытие) {
            student.setCurrentClass(null);
            studentRepository.save(student);
        }
        
        StudentMovement savedMovement = movementRepository.save(movement);
        return mapToDTO(savedMovement);
    }
    
    @Transactional(readOnly = true)
    public StudentMovementDTO getMovementById(Integer id) {
        StudentMovement movement = movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movement not found with id: " + id));
        return mapToDTO(movement);
    }
    
    @Transactional(readOnly = true)
    public List<StudentMovementDTO> getMovementsByStudent(Integer studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        return movementRepository.findByStudent(student).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentMovementDTO> getMovementsByDateRange(LocalDate startDate, LocalDate endDate) {
        return movementRepository.findByMovementDateBetween(startDate, endDate).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentMovementDTO> getMovementsByType(MovementType type) {
        return movementRepository.findByMovementType(type).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentMovementDTO> searchMovements(Integer studentId, MovementType movementType) {
        return movementRepository.searchMovements(studentId, movementType).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentMovementDTO> getMovementsByClass(Integer classId) {
        if (!classRepository.existsById(classId)) {
            throw new ResourceNotFoundException("Class not found with id: " + classId);
        }
        
        return movementRepository.findByClassId(classId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public StudentMovementDTO getLatestMovementByStudent(Integer studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }
        
        List<StudentMovement> movements = movementRepository.findLatestMovementsByStudentId(studentId);
        if (movements.isEmpty()) {
            throw new ResourceNotFoundException("No movements found for student with id: " + studentId);
        }
        return mapToDTO(movements.get(0));
    }
    
    @Transactional
    public void deleteMovement(Integer id) {
        if (!movementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movement not found with id: " + id);
        }
        movementRepository.deleteById(id);
    }
    
    private StudentMovementDTO mapToDTO(StudentMovement entity) {
        StudentMovementDTO dto = new StudentMovementDTO();
        dto.setId(entity.getId());
        dto.setStudentId(entity.getStudent().getId());
        dto.setStudentName(entity.getStudent().getLastName() + " " + 
                          entity.getStudent().getFirstName());
        
        if (entity.getFromClass() != null) {
            dto.setFromClassId(entity.getFromClass().getId());
            dto.setFromClassName(entity.getFromClass().getClassNumber() + 
                                entity.getFromClass().getClassLetter());
        }
        
        dto.setToClassId(entity.getToClass().getId());
        dto.setToClassName(entity.getToClass().getClassNumber() + 
                          entity.getToClass().getClassLetter());
        
        dto.setMovementDate(entity.getMovementDate());
        dto.setMovementType(entity.getMovementType());
        dto.setReason(entity.getReason());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt().toLocalDate());
        
        return dto;
    }
}