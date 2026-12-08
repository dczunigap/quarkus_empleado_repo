package com.mx.repository;

import com.mx.entity.EmployeeEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class EmployeeRepository implements PanacheRepository<EmployeeEntity> {

  public List<EmployeeEntity> findByFirstNameContaining(String name) {
    return list("LOWER(firstName) LIKE LOWER(?1)", "%" + name.trim() + "%");
  }
}
