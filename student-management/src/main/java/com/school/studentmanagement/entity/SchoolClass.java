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
public class SchoolClass {
    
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
    
    @OneToMany(mappedBy = "schoolClass", fetch = FetchType.LAZY)
    private List<Student> students;
    
    @OneToMany(mappedBy = "fromClass", fetch = FetchType.LAZY)
    private List<StudentMovement> outgoingMovements;
    
    @OneToMany(mappedBy = "toClass", fetch = FetchType.LAZY)
    private List<StudentMovement> incomingMovements;
    
    @OneToMany(mappedBy = "currentClass", fetch = FetchType.LAZY)
    private List<Student> currentStudents;
}