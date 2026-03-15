package com.school.studentmanagement.service;

import com.school.studentmanagement.dto.StudentDTO;
import com.school.studentmanagement.entity.SchoolClass;
import com.school.studentmanagement.entity.Student;
import com.school.studentmanagement.entity.enums.StudentStatus;
import com.school.studentmanagement.exception.ResourceNotFoundException;
import com.school.studentmanagement.exception.DuplicateResourceException;
import com.school.studentmanagement.repository.ClassRepository;
import com.school.studentmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {
    
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    
    @Transactional
    public StudentDTO createStudent(StudentDTO studentDTO) {
        // Проверка уникальности email
        if (studentDTO.getEmail() != null && 
            studentRepository.findByEmail(studentDTO.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email already exists: " + studentDTO.getEmail());
        }
        
        // Проверка уникальности личного дела
        if (studentDTO.getPersonalFileNumber() != null &&
            studentRepository.findByPersonalFileNumber(studentDTO.getPersonalFileNumber()).isPresent()) {
            throw new DuplicateResourceException("Personal file number already exists: " + 
                                                studentDTO.getPersonalFileNumber());
        }
        
        Student student = mapToEntity(studentDTO);
        Student savedStudent = studentRepository.save(student);
        return mapToDTO(savedStudent);
    }
    
    @Transactional
    public StudentDTO updateStudent(Integer id, StudentDTO studentDTO) {
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        
        // Проверка уникальности email (если изменился)
        if (studentDTO.getEmail() != null && !studentDTO.getEmail().equals(existingStudent.getEmail())) {
            if (studentRepository.findByEmail(studentDTO.getEmail()).isPresent()) {
                throw new DuplicateResourceException("Email already exists: " + studentDTO.getEmail());
            }
        }
        
        // Проверка уникальности личного дела (если изменился)
        if (studentDTO.getPersonalFileNumber() != null && 
            !studentDTO.getPersonalFileNumber().equals(existingStudent.getPersonalFileNumber())) {
            if (studentRepository.findByPersonalFileNumber(studentDTO.getPersonalFileNumber()).isPresent()) {
                throw new DuplicateResourceException("Personal file number already exists: " + 
                                                    studentDTO.getPersonalFileNumber());
            }
        }
        
        updateEntityFromDTO(existingStudent, studentDTO);
        Student updatedStudent = studentRepository.save(existingStudent);
        return mapToDTO(updatedStudent);
    }
    
    @Transactional(readOnly = true)
    public StudentDTO getStudentById(Integer id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return mapToDTO(student);
    }
    
    @Transactional(readOnly = true)
    public List<StudentDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByClass(Integer classId) {
        return studentRepository.findByClassId(classId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByCurrentClass(Integer classId) {
        return studentRepository.findByCurrentClassId(classId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentDTO> searchStudentsByName(String name) {
        return studentRepository.searchByName(name).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByStatus(StudentStatus status) {
        return studentRepository.findByStatus(status).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<StudentDTO> getStudentsByBirthDateRange(LocalDate startDate, LocalDate endDate) {
        return studentRepository.findByBirthDateBetween(startDate, endDate).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteStudent(Integer id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
    
    @Transactional
    public StudentDTO assignToClass(Integer studentId, Integer classId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + classId));
        
        student.setCurrentClass(schoolClass);
        Student updatedStudent = studentRepository.save(student);
        return mapToDTO(updatedStudent);
    }
    
    @Transactional
    public StudentDTO removeFromClass(Integer studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        student.setCurrentClass(null);
        Student updatedStudent = studentRepository.save(student);
        return mapToDTO(updatedStudent);
    }
    
    @Transactional
    public StudentDTO changeStatus(Integer studentId, StudentStatus newStatus) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
        
        student.setStatus(newStatus);
        Student updatedStudent = studentRepository.save(student);
        return mapToDTO(updatedStudent);
    }
    
    private Student mapToEntity(StudentDTO dto) {
        Student student = new Student();
        updateEntityFromDTO(student, dto);
        return student;
    }
    
    private void updateEntityFromDTO(Student student, StudentDTO dto) {
        student.setLastName(dto.getLastName());
        student.setFirstName(dto.getFirstName());
        student.setMiddleName(dto.getMiddleName());
        student.setBirthDate(dto.getBirthDate());
        student.setGender(dto.getGender());
        student.setPersonalFileNumber(dto.getPersonalFileNumber());
        student.setEnrollmentDate(dto.getEnrollmentDate());
        student.setAddress(dto.getAddress());
        student.setPhoneNumber(dto.getPhoneNumber());
        student.setEmail(dto.getEmail());
        student.setMedicalGroup(dto.getMedicalGroup());
        student.setStatus(dto.getStatus());
        
        // Устанавливаем основной класс
        if (dto.getClassId() != null) {
            SchoolClass schoolClass = classRepository.findById(dto.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + dto.getClassId()));
            student.setSchoolClass(schoolClass);
        }
        
        // Устанавливаем текущий класс
        if (dto.getCurrentClassId() != null) {
            SchoolClass currentClass = classRepository.findById(dto.getCurrentClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Current class not found with id: " + dto.getCurrentClassId()));
            student.setCurrentClass(currentClass);
        } else {
            student.setCurrentClass(null);
        }
    }
    
    private StudentDTO mapToDTO(Student entity) {
        StudentDTO dto = new StudentDTO();
        dto.setId(entity.getId());
        dto.setLastName(entity.getLastName());
        dto.setFirstName(entity.getFirstName());
        dto.setMiddleName(entity.getMiddleName());
        dto.setBirthDate(entity.getBirthDate());
        dto.setGender(entity.getGender());
        dto.setPersonalFileNumber(entity.getPersonalFileNumber());
        dto.setEnrollmentDate(entity.getEnrollmentDate());
        dto.setAddress(entity.getAddress());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setEmail(entity.getEmail());
        dto.setMedicalGroup(entity.getMedicalGroup());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        if (entity.getSchoolClass() != null) {
            dto.setClassId(entity.getSchoolClass().getId());
            dto.setClassName(entity.getSchoolClass().getClassNumber() + 
                            entity.getSchoolClass().getClassLetter());
        }
        
        if (entity.getCurrentClass() != null) {
            dto.setCurrentClassId(entity.getCurrentClass().getId());
            dto.setCurrentClassName(entity.getCurrentClass().getClassNumber() + 
                                   entity.getCurrentClass().getClassLetter());
        }
        
        return dto;
    }
}