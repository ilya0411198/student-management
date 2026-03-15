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
    
    @NotNull(message = "Необходимо указать номер класса")
    @Min(value = 1, message = "Номер класса не может быть меньше 1")
    @Max(value = 11, message = "Номер класса не может быть больше 11")
    private Integer classNumber;
    
    @NotBlank(message = "Буква класса обязательна")
    @Size(min = 1, max = 1, message = "Буква класса должна быть ровно одним символом")
    @Pattern(regexp = "^[А-Яа-яA-Za-z]$", message = "Буква класса должна быть буквой")
    private String classLetter;
    
    @NotBlank(message = "Учитель класса обязателен")
    @Size(max = 100, message = "Имя учителя не должно превышать 100 символов")
    private String classTeacher;
    
    @NotBlank(message = "Учебный год обязателен")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Учебный год должен быть в формате ГГГГ-ГГГГ")
    private String academicYear;
    
    @NotNull(message = "Номер кабинета обязателен")
    @Min(value = 1, message = "Номер кабинета должен быть положительным")
    private Integer cabinetNumber;
    
    private Integer studentsCount;
    private List<Integer> studentIds;
}