package com.employee.service.impl;

import com.employee.model.dto.EmployeeDto;
import java.util.*;

public interface EmployeeService {

    EmployeeDto saveEmployee(EmployeeDto employeeDto);

    EmployeeDto updateEmployee(Long id, EmployeeDto employeeDto);

    void deleteEmployee(Long id);

    EmployeeDto getSingleEmployee(Long id);

    List <EmployeeDto> getAllEmployees();

    EmployeeDto getEmployeeByEmpCodeAndCompanyName(String empCode, String companyName);
}
