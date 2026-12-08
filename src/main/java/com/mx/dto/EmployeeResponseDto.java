package com.mx.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mx.entity.EmployeeEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmployeeResponseDto(
    Long id,
    String firstName,
    String middleName,
    String lastName,
    String secondLastName,
    Integer age,
    String gender,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    LocalDate birthDate,
    String position,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    LocalDateTime createdAt,
    Boolean active
) {
  public static EmployeeResponseDto fromEntity(EmployeeEntity entity) {
    return new EmployeeResponseDto(
        entity.id,
        entity.firstName,
        entity.middleName,
        entity.lastName,
        entity.secondLastName,
        entity.age,
        entity.gender,
        entity.birthDate,
        entity.position,
        entity.createdAt,
        entity.active
    );
  }
}
