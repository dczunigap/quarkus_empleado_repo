package com.mx.api;

import com.mx.business.EmployeeBusiness;
import com.mx.dto.EmployeeRequestDto;
import com.mx.dto.EmployeeResponseDto;
import com.mx.dto.EmployeeUpdateDto;
import com.mx.exceptions.EmployeeNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EmployeeService implements EmployeeApi {

    @Inject
    EmployeeBusiness employeeBusiness;

    @Override
    public Response getAll() {
        List<EmployeeResponseDto> employees = employeeBusiness.getAllEmployees();
        return Response.ok(employees).build();
    }

    @Override
    public Response getById(Long id) {
        try {
            EmployeeResponseDto employee = employeeBusiness.getEmployeeById(id);
            return Response.ok(employee).build();
        } catch (EmployeeNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }

    @Override
    public Response searchByName(String name) {
        List<EmployeeResponseDto> results = employeeBusiness.searchEmployeesByName(name);
        return Response.ok(results).build();
    }

    @Override
    public Response create(List<EmployeeRequestDto> employees) {
        List<EmployeeResponseDto> created = employeeBusiness.createEmployees(employees);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @Override
    public Response update(Long id, EmployeeUpdateDto employee) {
        try {
            EmployeeResponseDto updated = employeeBusiness.updateEmployee(id, employee);
            return Response.ok(updated).build();
        } catch (EmployeeNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }

    @Override
    public Response delete(Long id) {
        try {
            employeeBusiness.deleteEmployee(id);
            return Response.noContent().build();
        } catch (EmployeeNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", e.getMessage()))
                .build();
        }
    }
}
