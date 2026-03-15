package com.school.studentmanagement.dto;

import com.school.studentmanagement.entity.enums.Gender;
import com.school.studentmanagement.entity.enums.MedicalGroup;
import com.school.studentmanagement.entity.enums.StudentStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    
    private Integer id;
    
    @NotBlank(message = "Фамилия обязательна")
    @Size(max = 50, message = "Фамилия не должна превышать 50 символов")
    private String lastName;
    
    @NotBlank(message = "Имя обязательно")
    @Size(max = 50, message = "Имя не должно превышать 50 символов")
    private String firstName;
    
    @Size(max = 50, message = "Отчество не должно превышать 50 символов")
    private String middleName;
    
    @Past(message = "Дата рождения должна быть в прошлом")
    private LocalDate birthDate;
    
    @NotNull(message = "Класс ID обязателен")
    private Integer classId;
    private String className;
    
    private Gender gender;
    
    @Size(max = 20, message = "Номер личного дела не должен превышать 20 символов")
    private String personalFileNumber;
    
    @PastOrPresent(message = "Дата зачисления не может быть в будущем")
    private LocalDate enrollmentDate;
    
    private String address;
    
    @Pattern(regexp = "^\\+?[0-9\\-\\s]+$", message = "Некорректный формат телефона")
    @Size(max = 20, message = "Телефон не должен превышать 20 символов")
    private String phoneNumber;
    
    @Email(message = "Некорректный формат email")
    @Size(max = 100, message = "Email не должен превышать 100 символов")
    private String email;
    
    private MedicalGroup medicalGroup;
    private StudentStatus status;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private Integer currentClassId;
    private String currentClassName;
}