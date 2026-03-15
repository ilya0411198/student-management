package com.school.studentmanagement.dto;

import com.school.studentmanagement.entity.enums.MovementType;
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
    
    @NotNull(message = "ID студента обязательно")
    private Integer studentId;
    private String studentName;
    
    private Integer fromClassId;
    private String fromClassName;
    
    @NotNull(message = "ID целевого класса обязателен")
    private Integer toClassId;
    private String toClassName;
    
    @NotNull(message = "Дата перемещения обязательна")
    @PastOrPresent(message = "Дата перемещения не может быть в будущем")
    private LocalDate movementDate;
    
    @NotNull(message = "Тип перемещения обязателен")
    private MovementType movementType;
    
    @Size(max = 1000, message = "Причина не должна превышать 1000 символов")
    private String reason;
    
    private String createdBy;
    private LocalDate createdAt;
}