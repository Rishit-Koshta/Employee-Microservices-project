package com.employee.service;

import com.common_lib.exception.BadRequestException;
import com.common_lib.exception.ResourceNotFoundException;
import com.employee.client.AddressClient;

import com.employee.model.dto.AddressDto;
import com.employee.model.dto.EmployeeDto;
import com.employee.model.entity.Employee;
import com.employee.repository.EmployeeRepository;
import com.employee.service.impl.EmployeeService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class EmployeeServiceImpl implements EmployeeService {


    private final EmployeeRepository employeeRepository;

    private final ModelMapper modelMapper;

    private final AddressClient addressClient;

    public EmployeeServiceImpl (EmployeeRepository employeeRepository, ModelMapper modelMapper, AddressClient addressClient){
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.addressClient = addressClient;
    }

    Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Value("${greeting}")
    private String greeting;

    @Value("${common.greeting}")
    private String commonGreeting;

    @Override
    public EmployeeDto saveEmployee(EmployeeDto employeeDto) {
        if(employeeDto.getId() != null){
            throw new RuntimeException("Employee Already exists");
        }
        Employee entity = modelMapper.map(employeeDto,Employee.class);
        entity.setCreatedAt(LocalDateTime.now());
        Employee saveEntity = employeeRepository.save(entity);
        return modelMapper.map(saveEntity,EmployeeDto.class);
    }

    @Override
    public EmployeeDto updateEmployee(Long id, EmployeeDto employeeDto) {
        if (id == null || employeeDto.getId() == null) {
            throw new BadRequestException("Employee doesn't exists");
        }
        if(!Objects.equals(id,employeeDto.getId())){
            throw new BadRequestException("Id mismatch");
        }
        employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("id not found"));
        Employee entity = modelMapper.map(employeeDto, Employee.class);
        entity.setUpdatedAt(LocalDateTime.now());
        Employee UpdateEmployee = employeeRepository.save(entity);
        return modelMapper.map(UpdateEmployee, EmployeeDto.class);

    }


    @Override
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Employee not found"));
        employeeRepository.delete(employee);
    }

    @Override
    public EmployeeDto getSingleEmployee(Long id) {

        System.out.println("Greeting: " + greeting);
        System.out.println("Common Greeting: " + commonGreeting);
//        try{
//            Thread.sleep(6000);
//        }catch(InterruptedException e){
//            throw new RuntimeException(e);
//        }

        Employee employee = employeeRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Employee not found with id: " + id));
        List<AddressDto> addresses = new ArrayList<>();
        EmployeeDto dto =  modelMapper.map(employee,EmployeeDto.class);
        try{
            addresses = addressClient.getAddressByempId(employee.getId());
            dto.setAddress(addresses);
        }catch (Exception e){
            log.info("No address found for employee id : {}",employee.getId());
        }

        return dto;
    }

    @Override
    public List<EmployeeDto> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        if(employees.isEmpty()){
            throw new ResourceNotFoundException("No  employees found");
        }

        List<EmployeeDto> employeeDtoList  = employees.stream().map( emp -> modelMapper.map(emp,EmployeeDto.class)).toList();
        List<EmployeeDto> response = new ArrayList<>();

        for(EmployeeDto employee : employeeDtoList){
            List<AddressDto> addresses = new ArrayList<>();
            try{
                addresses = addressClient.getAddressByempId(employee.getId());
                employee.setAddress(addresses);
            }catch (Exception e){
                log.info("No address found for employee id : {}",employee.getId());
            }

            response.add(employee);
        }

        return response;
    }

    @Override
    public EmployeeDto getEmployeeByEmpCodeAndCompanyName(String empCode, String companyName){
        Employee employee = employeeRepository.findByEmpCodeAndCompanyName(empCode,companyName).orElseThrow(()-> new ResourceNotFoundException("Employee not found with EmpCode" + empCode + "CompanyName" + companyName));
        return modelMapper.map(employee,EmployeeDto.class);
    }

}
