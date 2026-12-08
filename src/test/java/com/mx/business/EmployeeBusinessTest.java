package com.mx.business;

import com.mx.dto.EmployeeRequestDto;
import com.mx.dto.EmployeeResponseDto;
import com.mx.dto.EmployeeUpdateDto;
import com.mx.entity.EmployeeEntity;
import com.mx.exceptions.EmployeeNotFoundException;
import com.mx.repository.EmployeeRepository;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeBusinessTest {

    @Mock
    EmployeeRepository employeeRepository;

    @InjectMocks
    EmployeeBusiness employeeBusiness;

    private EmployeeEntity sampleEntity;

    @BeforeEach
    void setUp() {
        sampleEntity = new EmployeeEntity();
        sampleEntity.id = 1L;
        sampleEntity.firstName = "David";
        sampleEntity.middleName = "Candelario";
        sampleEntity.lastName = "Zúñiga";
        sampleEntity.secondLastName = "Pérez";
        sampleEntity.age = 32;
        sampleEntity.gender = "Male";
        sampleEntity.birthDate = LocalDate.of(1994, 5, 15);
        sampleEntity.position = "Senior Java Developer";
        sampleEntity.createdAt = LocalDateTime.now();
        sampleEntity.active = true;
    }

    @Test
    void testGetAllEmployees_Success() {
        when(employeeRepository.listAll()).thenReturn(List.of(sampleEntity));

        List<EmployeeResponseDto> result = employeeBusiness.getAllEmployees();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("David", result.getFirst().firstName());
        verify(employeeRepository, times(1)).listAll();
    }

    @Test
    void testGetEmployeeById_Success() {
        when(employeeRepository.findByIdOptional(1L)).thenReturn(Optional.of(sampleEntity));

        EmployeeResponseDto result = employeeBusiness.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("David", result.firstName());
    }

    @Test
    void testGetEmployeeById_NotFound() {
        when(employeeRepository.findByIdOptional(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeBusiness.getEmployeeById(99L));
    }

    @Test
    void testSearchEmployeesByName_Success() {
        when(employeeRepository.findByFirstNameContaining("car")).thenReturn(List.of(sampleEntity));

        List<EmployeeResponseDto> result = employeeBusiness.searchEmployeesByName("car");

        assertFalse(result.isEmpty());
        assertEquals("David", result.getFirst().firstName());
    }

    @Test
    void testSearchEmployeesByName_BlankQueryThrowsException() {
        assertThrows(BadRequestException.class, () -> employeeBusiness.searchEmployeesByName("   "));
        verify(employeeRepository, never()).findByFirstNameContaining("   ");
    }

    @Test
    void testCreateEmployees_Success() {
        EmployeeRequestDto request = new EmployeeRequestDto(
            "Ana", "Maria", "Lopez", "Ruiz",
            28, "Female", LocalDate.of(1998, 3, 10),
            "Backend Developer", true
        );

        doNothing().when(employeeRepository).persist(anyList());

        List<EmployeeResponseDto> created = employeeBusiness.createEmployees(List.of(request));

        assertEquals(1, created.size());
        assertEquals("Ana", created.getFirst().firstName());
        verify(employeeRepository, times(1)).persist(anyList());
    }

    @Test
    void testUpdateEmployee_PartialSuccess() {
        EmployeeUpdateDto updateDTO = new EmployeeUpdateDto(
            null, null, null, null,
            33, null, null, "Lead Java Architect", null
        );

        when(employeeRepository.findByIdOptional(1L)).thenReturn(Optional.of(sampleEntity));

        EmployeeResponseDto updated = employeeBusiness.updateEmployee(1L, updateDTO);

        assertEquals("David", updated.firstName()); // Preserved
        assertEquals(33, updated.age()); // Updated
        assertEquals("Lead Java Architect", updated.position()); // Updated
    }

    @Test
    void testUpdateEmployee_NotFound() {
        EmployeeUpdateDto updateDTO = new EmployeeUpdateDto(
            null, null, null, null, null, null, null, "Tech Lead", null
        );
        when(employeeRepository.findByIdOptional(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeBusiness.updateEmployee(99L, updateDTO));
    }

    @Test
    void testDeleteEmployee_Success() {
        when(employeeRepository.deleteById(1L)).thenReturn(true);

        employeeBusiness.deleteEmployee(1L);

        verify(employeeRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteEmployee_NotFound() {
        when(employeeRepository.deleteById(99L)).thenReturn(false);

        assertThrows(EmployeeNotFoundException.class, () -> employeeBusiness.deleteEmployee(99L));
    }
}
