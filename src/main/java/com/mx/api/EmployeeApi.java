package com.mx.api;

import com.mx.dto.EmployeeRequestDto;
import com.mx.dto.EmployeeUpdateDto;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Employees", description = "Operations for managing employee records")
public interface EmployeeApi {

  @GET
  @Operation(summary = "Get all employees", description = "Retrieves the list of all registered employees.")
  @APIResponse(responseCode = "200", description = "List of employees retrieved successfully")
  Response getAll();

  @GET
  @Path("/{id}")
  @Operation(summary = "Get employee by ID", description = "Find employee using their unique ID.")
  @APIResponse(responseCode = "200", description = "Employee found successfully")
  @APIResponse(responseCode = "404", description = "The employee with the requested ID does not exist")
  Response getById(@PathParam("id") Long id);

  @GET
  @Path("/search")
  @Operation(summary = "Search employees by name", description = "Partial case-insensitive search by employee first name.")
  @APIResponse(responseCode = "200", description = "Matching employees retrieved successfully")
  @APIResponse(responseCode = "400", description = "Invalid or missing name query parameter")
  Response searchByName(@QueryParam("name") String name);

  @POST
  @Operation(summary = "Create employee(s)", description = "Inserts one or multiple employees in a single request.")
  @APIResponse(responseCode = "201", description = "Employee(s) created successfully")
  @APIResponse(responseCode = "400", description = "Invalid employee payload")
  Response create(@Valid List<EmployeeRequestDto> employees);

  @PUT
  @Path("/{id}")
  @Operation(summary = "Update employee", description = "Updates all or some fields of an existing employee.")
  @APIResponse(responseCode = "200", description = "Employee updated successfully")
  @APIResponse(responseCode = "404", description = "The employee with the requested ID does not exist")
  Response update(@PathParam("id") Long id, @Valid EmployeeUpdateDto employee);

  @DELETE
  @Path("/{id}")
  @Operation(summary = "Delete employee", description = "Deletes an existing employee by ID.")
  @APIResponse(responseCode = "204", description = "Employee deleted successfully")
  @APIResponse(responseCode = "404", description = "The employee with the requested ID does not exist")
  Response delete(@PathParam("id") Long id);
}
