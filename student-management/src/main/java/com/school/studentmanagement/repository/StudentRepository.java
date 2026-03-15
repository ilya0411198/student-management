package com.school.studentmanagement.repository;

import com.school.studentmanagement.entity.Student;
import com.school.studentmanagement.entity.SchoolClass;
import com.school.studentmanagement.entity.enums.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    
    List<Student> findBySchoolClass(SchoolClass schoolClass);
    
    @Query("SELECT s FROM Student s WHERE s.schoolClass.id = :classId")
    List<Student> findByClassId(@Param("classId") Integer classId);
    
    @Query("SELECT s FROM Student s WHERE s.currentClass.id = :classId")
    List<Student> findByCurrentClassId(@Param("classId") Integer classId);
    
    Optional<Student> findByPersonalFileNumber(String personalFileNumber);
    
    Optional<Student> findByEmail(String email);
    
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(s.middleName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Student> searchByName(@Param("name") String name);
    
    List<Student> findByStatus(StudentStatus status);
    
    List<Student> findByBirthDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.schoolClass.id = :classId")
    long countStudentsByClassId(@Param("classId") Integer classId);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.status = :status")
    long countByStatus(@Param("status") StudentStatus status);
}