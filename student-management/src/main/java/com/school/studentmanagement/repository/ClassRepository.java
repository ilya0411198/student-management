package com.school.studentmanagement.repository;

import com.school.studentmanagement.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<SchoolClass, Integer> {
    
    Optional<SchoolClass> findByClassNumberAndClassLetter(Integer classNumber, String classLetter);
    
    List<SchoolClass> findByClassTeacherContainingIgnoreCase(String teacherName);
    
    List<SchoolClass> findByAcademicYear(String academicYear);
    
    @Query("SELECT c FROM SchoolClass c WHERE c.classNumber = :classNumber")
    List<SchoolClass> findByClassNumber(@Param("classNumber") Integer classNumber);
    
    boolean existsByClassNumberAndClassLetter(Integer classNumber, String classLetter);
    
    @Query("SELECT c FROM SchoolClass c LEFT JOIN FETCH c.students WHERE c.id = :id")
    Optional<SchoolClass> findByIdWithStudents(@Param("id") Integer id);
    
    @Query("SELECT DISTINCT c FROM SchoolClass c LEFT JOIN FETCH c.students")
    List<SchoolClass> findAllWithStudents();
}