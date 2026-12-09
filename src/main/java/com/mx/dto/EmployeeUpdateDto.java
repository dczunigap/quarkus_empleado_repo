package com.mx.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mx.entity.EmployeeEntity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

public record EmployeeUpdateDto(

    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    String firstName,

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    String middleName,

    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    String lastName,

    @Size(max = 100, message = "Second last name must not exceed 100 characters")
    String secondLastName,

    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 100, message = "Age must not exceed 100")
    Integer age,

    @Size(min = 1, max = 20, message = "Gender must be between 1 and 20 characters")
    String gender,

    @Past(message = "Birth date must be in the past")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    @Schema(type = SchemaType.STRING, pattern = "dd-MM-yyyy", example = "15-05-1994")
    LocalDate birthDate,


    @Size(min = 1, max = 150, message = "Position must be between 1 and 150 characters")
    String position,

    Boolean active
) {
  public void applyUpdatesTo(EmployeeEntity entity) {
    if (this.firstName != null && !this.firstName.isBlank()) {
      entity.firstName = this.firstName.trim();
    }
    if (this.middleName != null) {
      entity.middleName = this.middleName.trim();
    }
    if (this.lastName != null && !this.lastName.isBlank()) {
      entity.lastName = this.lastName.trim();
    }
    if (this.secondLastName != null) {
      entity.secondLastName = this.secondLastName.trim();
    }
    if (this.age != null) {
      entity.age = this.age;
    }
    if (this.gender != null && !this.gender.isBlank()) {
      entity.gender = this.gender.trim();
    }
    if (this.birthDate != null) {
      entity.birthDate = this.birthDate;
    }
    if (this.position != null && !this.position.isBlank()) {
      entity.position = this.position.trim();
    }
    if (this.active != null) {
      entity.active = this.active;
    }
  }
}
