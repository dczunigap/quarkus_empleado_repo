package com.mx.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mx.entity.EmployeeEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

public record EmployeeRequestDto(

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    String firstName,

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    String middleName,

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    String lastName,

    @Size(max = 100, message = "Second last name must not exceed 100 characters")
    String secondLastName,

    @NotNull(message = "Age is required")
    Integer age,

    @NotBlank(message = "Gender is required")
    @Size(max = 20, message = "Gender must not exceed 20 characters")
    String gender,

    @NotNull(message = "Birth date is required")
    @Past(message = "Birth date must be in the past")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    @Schema(type = SchemaType.STRING, pattern = "dd-MM-yyyy", example = "15-05-1998")
    LocalDate birthDate,

    @NotBlank(message = "Position is required")
    @Size(max = 150, message = "Position must not exceed 150 characters")
    String position,

    Boolean active
) {
  public EmployeeEntity toEntity() {
    EmployeeEntity entity = new EmployeeEntity();
    entity.firstName = this.firstName.trim();
    entity.middleName = this.middleName != null ? this.middleName.trim() : null;
    entity.lastName = this.lastName.trim();
    entity.secondLastName = this.secondLastName != null ? this.secondLastName.trim() : null;
    entity.age = this.age;
    entity.gender = this.gender.trim();
    entity.birthDate = this.birthDate;
    entity.position = this.position.trim();
    entity.active = this.active != null ? this.active : Boolean.TRUE;
    return entity;
  }
}
