package com.school.studentmanagement.repository;

import com.school.studentmanagement.entity.StudentMovement;
import com.school.studentmanagement.entity.enums.MovementType;
import com.school.studentmanagement.entity.Student;
import com.school.studentmanagement.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudentMovementRepository extends JpaRepository<StudentMovement, Integer> {
    
    List<StudentMovement> findByStudent(Student student);
    
    List<StudentMovement> findByFromClass(SchoolClass fromClass);
    
    List<StudentMovement> findByToClass(SchoolClass toClass);
    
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