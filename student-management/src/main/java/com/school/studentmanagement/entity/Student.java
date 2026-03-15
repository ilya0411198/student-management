package com.school.studentmanagement.entity;

import com.school.studentmanagement.entity.enums.Gender;
import com.school.studentmanagement.entity.enums.MedicalGroup;
import com.school.studentmanagement.entity.enums.StudentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
    
    @Column(name = "last_name", length = 50)
    private String lastName;
    
    @Column(name = "first_name", length = 50)
    private String firstName;
    
    @Column(name = "middle_name", length = 50)
    private String middleName;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;
    
    @Column(name = "personal_file_number", length = 20, unique = true)
    private String personalFileNumber;
    
    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    
    @Column(name = "email", length = 100, unique = true)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "medical_group")
    private MedicalGroup medicalGroup;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StudentStatus status;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_class_id")
    private SchoolClass currentClass;
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudentMovement> movements;
}