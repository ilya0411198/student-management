
1. Сначала Enum
MovementType.java
java
package com.school.studentmanagement.entity;

public enum MovementType {
    зачисление,
    перевод,
    выбытие
}
2. Entity классы (в порядке зависимостей)
Class.java
java
package com.school.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "classes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Class {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "class_number")
    private Integer classNumber;
    
    @Column(name = "class_letter", length = 2)
    private String classLetter;
    
    @Column(name = "class_teacher", length = 100)
    private String classTeacher;
    
    @Column(name = "academic_year", length = 9)
    private String academicYear;
    
    @Column(name = "cabinet_number")
    private Integer cabinetNumber;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "currentClass", fetch = FetchType.LAZY)
    private List<Student> students;
    
    @OneToMany(mappedBy = "fromClass", fetch = FetchType.LAZY)
    private List<StudentMovement> outgoingMovements;
    
    @OneToMany(mappedBy = "toClass", fetch = FetchType.LAZY)
    private List<StudentMovement> incomingMovements;
}
Student.java
java
package com.school.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;
    
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;
    
    @Column(name = "middle_name", length = 50)
    private String middleName;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_class_id")
    private Class currentClass;
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudentMovement> movements;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
StudentMovement.java
java
package com.school.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_movements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentMovement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_class_id")
    private Class fromClass;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_class_id", nullable = false)
    private Class toClass;
    
    @Column(name = "movement_date", nullable = false)
    private LocalDate movementDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false)
    private MovementType movementType;
    
    @Column(columnDefinition = "TEXT")
    private String reason;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
3. DTO классы
ClassDTO.java
java
package com.school.studentmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassDTO {
    
    private Integer id;
    
    @NotNull(message = "Class number is required")
    @Min(value = 1, message = "Class number must be at least 1")
    @Max(value = 11, message = "Class number must be at most 11")
    private Integer classNumber;
    
    @NotBlank(message = "Class letter is required")
    @Size(min = 1, max = 2, message = "Class letter must be between 1 and 2 characters")
    @Pattern(regexp = "^[А-Яа-яA-Za-z]$", message = "Class letter must be a single letter")
    private String classLetter;
    
    @NotBlank(message = "Class teacher is required")
    @Size(max = 100, message = "Class teacher name must not exceed 100 characters")
    private String classTeacher;
    
    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must be in format YYYY-YYYY")
    private String academicYear;
    
    @NotNull(message = "Cabinet number is required")
    @Min(value = 1, message = "Cabinet number must be positive")
    private Integer cabinetNumber;
    
    private Integer studentsCount;
    
    private List<Integer> studentIds;
}
StudentMovementDTO.java
java
package com.school.studentmanagement.dto;


import com.school.studentmanagement.entity.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentMovementDTO {
    
    private Integer id;
    
    @NotNull(message = "Student ID is required")
    private Integer studentId;
    
    private String studentName;
    
    private Integer fromClassId;
    
    private String fromClassName;
    
    @NotNull(message = "Target class ID is required")
    private Integer toClassId;
    
    private String toClassName;
    
    @NotNull(message = "Movement date is required")
    @PastOrPresent(message = "Movement date cannot be in the future")
    private LocalDate movementDate;
    
    @NotNull(message = "Movement type is required")
    private MovementType movementType;
    
    @Size(max = 1000, message = "Reason must not exceed 1000 characters")
    private String reason;
    
    private String createdBy;
}
4. Repository интерфейсы
ClassRepository.java
java
package com.school.studentmanagement.repository;

import com.school.studentmanagement.entity.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<Class, Integer> {
    
    Optional<Class> findByClassNumberAndClassLetter(Integer classNumber, String classLetter);
    
    List<Class> findByClassTeacherContainingIgnoreCase(String teacherName);
    
    List<Class> findByAcademicYear(String academicYear);
    
    @Query("SELECT c FROM Class c WHERE c.classNumber = :classNumber")
    List<Class> findByClassNumber(@Param("classNumber") Integer classNumber);
    
    boolean existsByClassNumberAndClassLetter(Integer classNumber, String classLetter);
    
    @Query("SELECT c FROM Class c LEFT JOIN FETCH c.students WHERE c.id = :id")
    Optional<Class> findByIdWithStudents(@Param("id") Integer id);
    
    @Query("SELECT DISTINCT c FROM Class c LEFT JOIN FETCH c.students")
    List<Class> findAllWithStudents();
}
StudentRepository.java
java
package com.school.studentmanagement.repository;

import com.school.studentmanagement.entity.Student;
import com.school.studentmanagement.entity.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    
    List<Student> findByCurrentClass(Class currentClass);
    
    @Query("SELECT s FROM Student s WHERE s.currentClass.id = :classId")
    List<Student> findByClassId(@Param("classId") Integer classId);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.currentClass.id = :classId")
    long countStudentsByClassId(@Param("classId") Integer classId);
}
StudentMovementRepository.java
java
package com.school.studentmanagement.repository;

import com.school.studentmanagement.entity.StudentMovement;
import com.school.studentmanagement.entity.MovementType;
import com.school.studentmanagement.entity.Student;
import com.school.studentmanagement.entity.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudentMovementRepository extends JpaRepository<StudentMovement, Integer> {
    
    List<StudentMovement> findByStudent(Student student);
    
    List<StudentMovement> findByFromClass(Class fromClass);
    
    List<StudentMovement> findByToClass(Class toClass);
    
    List<StudentMovement> findByMovementDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<StudentMovement> findByMovementType(MovementType movementType);
    
    @Query("SELECT sm FROM StudentMovement sm " +
           "LEFT JOIN FETCH sm.student " +
           "LEFT JOIN FETCH sm.fromClass " +
           "LEFT JOIN FETCH sm.toClass " +
           "WHERE sm.student.id = :studentId " +
           "ORDER BY sm.movementDate DESC")
    List<StudentMovement> findLatestMovementsByStudentId(@Param("studentId") Integer studentId);
    
    @Query("SELECT sm FROM StudentMovement sm " +
           "LEFT JOIN FETCH sm.student " +
           "LEFT JOIN FETCH sm.fromClass " +
           "LEFT JOIN FETCH sm.toClass " +
           "WHERE (:studentId IS NULL OR sm.student.id = :studentId) " +
           "AND (:movementType IS NULL OR sm.movementType = :movementType)")
    List<StudentMovement> searchMovements(
            @Param("studentId") Integer studentId,
            @Param("movementType") MovementType movementType);
    
    @Query("SELECT COUNT(sm) FROM StudentMovement sm WHERE sm.student.id = :studentId")
    long countMovementsByStudentId(@Param("studentId") Integer studentId);
    
    @Query("SELECT sm FROM StudentMovement sm " +
           "WHERE sm.fromClass.id = :classId OR sm.toClass.id = :classId")
    List<StudentMovement> findByClassId(@Param("classId") Integer classId);
}
5. Exception классы
ResourceNotFoundException.java
java
package com.school.studentmanagement.exception;

public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
DuplicateResourceException.java
java
package com.school.studentmanagement.exception;

public class DuplicateResourceException extends RuntimeException {
    
    public DuplicateResourceException(String message) {
        super(message);
    }
}
6. Service классы
ClassService.java
java
package com.school.studentmanagement.service;

import com.school.studentmanagement.dto.ClassDTO;
import com.school.studentmanagement.entity.Class;
import com.school.studentmanagement.entity.Student;
import com.school.studentmanagement.exception.ResourceNotFoundException;
import com.school.studentmanagement.exception.DuplicateResourceException;
import com.school.studentmanagement.repository.ClassRepository;
import com.school.studentmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassService {
    
    private final ClassRepository classRepository;
    private final StudentRepository studentRepository;
    
    @Transactional
    public ClassDTO createClass(ClassDTO classDTO) {
        if (classRepository.existsByClassNumberAndClassLetter(
                classDTO.getClassNumber(), classDTO.getClassLetter())) {
            throw new DuplicateResourceException(
                String.format("Class %d%s already exists", 
                classDTO.getClassNumber(), classDTO.getClassLetter()));
        }
        
        Class classEntity = mapToEntity(classDTO);
        Class savedClass = classRepository.save(classEntity);
        return mapToDTO(savedClass);
    }
    
    @Transactional
    public ClassDTO updateClass(Integer id, ClassDTO classDTO) {
        Class existingClass = classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));
        
        if (!existingClass.getClassNumber().equals(classDTO.getClassNumber()) ||
            !existingClass.getClassLetter().equals(classDTO.getClassLetter())) {
            if (classRepository.existsByClassNumberAndClassLetter(
                    classDTO.getClassNumber(), classDTO.getClassLetter())) {
                throw new DuplicateResourceException(
                    String.format("Class %d%s already exists", 
                    classDTO.getClassNumber(), classDTO.getClassLetter()));
            }
        }
        
        existingClass.setClassNumber(classDTO.getClassNumber());
        existingClass.setClassLetter(classDTO.getClassLetter());
        existingClass.setClassTeacher(classDTO.getClassTeacher());
        existingClass.setAcademicYear(classDTO.getAcademicYear());
        existingClass.setCabinetNumber(classDTO.getCabinetNumber());
        
        Class updatedClass = classRepository.save(existingClass);
        return mapToDTO(updatedClass);
    }
    
    @Transactional(readOnly = true)
    public ClassDTO getClassById(Integer id) {
        Class classEntity = classRepository.findByIdWithStudents(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));
        return mapToDTO(classEntity);
    }
    
    @Transactional(readOnly = true)
    public List<ClassDTO> getAllClasses() {
        return classRepository.findAllWithStudents().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ClassDTO> getClassesByTeacher(String teacherName) {
        return classRepository.findByClassTeacherContainingIgnoreCase(teacherName).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ClassDTO> getClassesByAcademicYear(String academicYear) {
        return classRepository.findByAcademicYear(academicYear).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteClass(Integer id) {
        if (!classRepository.existsById(id)) {
            throw new ResourceNotFoundException("Class not found with id: " + id);
        }
        
        long studentsCount = studentRepository.countStudentsByClassId(id);
        if (studentsCount > 0) {
            throw new IllegalStateException("Cannot delete class with existing students");
        }
        
        classRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public long getStudentsCountInClass(Integer classId) {
        return studentRepository.countStudentsByClassId(classId);
    }
    
    private Class mapToEntity(ClassDTO dto) {
        Class classEntity = new Class();
        classEntity.setClassNumber(dto.getClassNumber());
        classEntity.setClassLetter(dto.getClassLetter());
        classEntity.setClassTeacher(dto.getClassTeacher());
        classEntity.setAcademicYear(dto.getAcademicYear());
        classEntity.setCabinetNumber(dto.getCabinetNumber());
        return classEntity;
    }
    
    private ClassDTO mapToDTO(Class entity) {
        ClassDTO dto = new ClassDTO();
        dto.setId(entity.getId());
        dto.setClassNumber(entity.getClassNumber());
        dto.setClassLetter(entity.getClassLetter());
        dto.setClassTeacher(entity.getClassTeacher());
        dto.setAcademicYear(entity.getAcademicYear());
        dto.setCabinetNumber(entity.getCabinetNumber());
        
        if (entity.getStudents() != null) {
            dto.setStudentsCount(entity.getStudents().size());
            dto.setStudentIds(entity.getStudents().stream()
                    .map(Student::getId)
                    .collect(Collectors.toList()));
        } else {
            dto.setStudentsCount(0);
        }
        
        return dto;
    }
}
StudentMovementService.java
java
package com.school.studentmanagement.service;

import com.school.studentmanagement.dto.StudentMovementDTO;
import com.school.studentmanagement.entity.*;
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
        
        Class toClass = classRepository.findById(movementDTO.getToClassId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Target class not found with id: " + movementDTO.getToClassId()));
        
        Class fromClass = null;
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
        return movementRepository.findByClassId(classId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public StudentMovementDTO getLatestMovementByStudent(Integer studentId) {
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
        
        return dto;
    }
}
7. Controller классы
ClassController.java
java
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
StudentMovementController.java
java
package com.school.studentmanagement.controller;

import com.school.studentmanagement.dto.StudentMovementDTO;
import com.school.studentmanagement.entity.MovementType;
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
8. Global Exception Handler
GlobalExceptionHandler.java
java
package com.school.studentmanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(DuplicateResourceException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.CONFLICT.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "An unexpected error occurred: " + ex.getMessage(),
            LocalDateTime.now()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
ErrorResponse.java
java
package com.school.studentmanagement.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
}