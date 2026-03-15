package com.school.studentmanagement.service;

import com.school.studentmanagement.dto.ClassDTO;
import com.school.studentmanagement.entity.SchoolClass;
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
        
        SchoolClass schoolClass = mapToEntity(classDTO);
        SchoolClass savedClass = classRepository.save(schoolClass);
        return mapToDTO(savedClass);
    }
    
    @Transactional
    public ClassDTO updateClass(Integer id, ClassDTO classDTO) {
        SchoolClass existingClass = classRepository.findById(id)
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
        
        SchoolClass updatedClass = classRepository.save(existingClass);
        return mapToDTO(updatedClass);
    }
    
    @Transactional(readOnly = true)
    public ClassDTO getClassById(Integer id) {
        SchoolClass schoolClass = classRepository.findByIdWithStudents(id)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + id));
        return mapToDTO(schoolClass);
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
    
    private SchoolClass mapToEntity(ClassDTO dto) {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setClassNumber(dto.getClassNumber());
        schoolClass.setClassLetter(dto.getClassLetter());
        schoolClass.setClassTeacher(dto.getClassTeacher());
        schoolClass.setAcademicYear(dto.getAcademicYear());
        schoolClass.setCabinetNumber(dto.getCabinetNumber());
        return schoolClass;
    }
    
    private ClassDTO mapToDTO(SchoolClass entity) {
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