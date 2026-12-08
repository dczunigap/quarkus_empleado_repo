package com.mx.business;

import com.mx.dto.EmployeeRequestDto;
import com.mx.dto.EmployeeResponseDto;
import com.mx.dto.EmployeeUpdateDto;
import com.mx.entity.EmployeeEntity;
import com.mx.exceptions.EmployeeNotFoundException;
import com.mx.repository.EmployeeRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

import java.util.List;

@ApplicationScoped
public class EmployeeBusiness {

    @Inject
    EmployeeRepository employeeRepository;

    public List<EmployeeResponseDto> getAllEmployees() {
        return employeeRepository.listAll()
            .stream()
            .map(EmployeeResponseDto::fromEntity)
            .toList();
    }

    public EmployeeResponseDto getEmployeeById(Long id) {
        EmployeeEntity entity = employeeRepository.findByIdOptional(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));

        return EmployeeResponseDto.fromEntity(entity);
    }

    public List<EmployeeResponseDto> searchEmployeesByName(String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Query parameter 'name' is required");
        }

        return employeeRepository.findByFirstNameContaining(name)
            .stream()
            .map(EmployeeResponseDto::fromEntity)
            .toList();
    }

    @Transactional
    public List<EmployeeResponseDto> createEmployees(List<EmployeeRequestDto> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new BadRequestException("At least one employee must be provided");
        }

        List<EmployeeEntity> entities = requests.stream()
            .map(EmployeeRequestDto::toEntity)
            .toList();

        employeeRepository.persist(entities);

        return entities.stream()
            .map(EmployeeResponseDto::fromEntity)
            .toList();
    }

    @Transactional
    public EmployeeResponseDto updateEmployee(Long id, EmployeeUpdateDto updateDTO) {
        EmployeeEntity existing = employeeRepository.findByIdOptional(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));

        updateDTO.applyUpdatesTo(existing);

        return EmployeeResponseDto.fromEntity(existing);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        boolean deleted = employeeRepository.deleteById(id);
        if (!deleted) {
            throw new EmployeeNotFoundException(id);
        }
    }
}
