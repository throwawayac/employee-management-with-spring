package com.tu.employeemanagement.service;

import org.hibernate.annotations.Changelog.Timestamp;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tu.employeemanagement.dto.EmployeeDto;
import com.tu.employeemanagement.exception.BadRequestException;
import com.tu.employeemanagement.exception.ConflictException;
import com.tu.employeemanagement.exception.ResourceNotFoundException;
import com.tu.employeemanagement.mapper.EmployeeMapper;
import com.tu.employeemanagement.misc.EmployeeManagementConstants.ExceptionMessages;
import com.tu.employeemanagement.misc.EmployeeManagementConstants.Paging;
import com.tu.employeemanagement.model.AppUser;
import com.tu.employeemanagement.model.Department;
import com.tu.employeemanagement.model.Employee;
import com.tu.employeemanagement.repository.AppUserRepository;
import com.tu.employeemanagement.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional // each public method runs in one transaction: its checks and its save succeed or fail together
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;
    private final EmployeeMapper employeeMapper;
    private final AppUserRepository appUserRepository;

    public Page<EmployeeDto> getAll(Long departmentId, String name, Pageable pageable) {

        for (Sort.Order order : pageable.getSort()) {
            if (!Paging.SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new BadRequestException(ExceptionMessages.BAD_REQUEST_MESSAGE);
            }
        }

        String namePattern = name == null ? "%" : "%" + name.toLowerCase() + "%";
        return employeeRepository.search(departmentId, namePattern, pageable).map(employeeMapper::toDto);
    }

    public EmployeeDto getById(Long id) {
        return employeeMapper.toDto(findEmployee(id));
    }

    // the employee behind a logged-in account (GET /api/employees/me). Not found: an account that isn't an employee,
    // like admin, or one whose employee was soft-deleted
    public EmployeeDto getByUsername(String username) {
        Employee employee = appUserRepository.findByUsername(username)
                .map(AppUser::getEmployee) // empty when users.employee_id is NULL
                .filter(linked -> !linked.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException(
                        ExceptionMessages.EMPLOYEE_FOR_USER_NOT_FOUND.formatted(username)));
        return employeeMapper.toDto(employee);
    }

    public EmployeeDto create(EmployeeDto dto) {
        // also counts soft-deleted employees: their email and phone number are still in the table's UNIQUE columns
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException(ExceptionMessages.EMPLOYEE_EMAIL_IN_USE);
        }
        // the phone number is optional, and existsByPhoneNumber(null) would match every employee without one
        if (dto.getPhoneNumber() != null && employeeRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new ConflictException(ExceptionMessages.EMPLOYEE_PHONE_NUMBER_IN_USE);
        }

        Employee employee = employeeMapper.toEntity(dto);
        employee.setId(null); // the database generates the id, ignore one sent by the client
        employee.setDepartment(departmentService.findDepartment(dto.getDepartmentId())); // the mapper ignores department
        return employeeMapper.toDto(employeeRepository.saveAndFlush(employee));
    }

    public EmployeeDto update(Long id, EmployeeDto dto) {
        Employee employee = findEmployee(id);
        // only check values that changed, otherwise the employee's own email/phone number would count as a duplicate
        if (!dto.getEmail().equals(employee.getEmail()) && employeeRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException(ExceptionMessages.EMPLOYEE_EMAIL_IN_USE);
        }
        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().equals(employee.getPhoneNumber())
                && employeeRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new ConflictException(ExceptionMessages.EMPLOYEE_PHONE_NUMBER_IN_USE);
        }
        Department department = departmentService.findDepartment(dto.getDepartmentId());

        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setProfilePicture(dto.getProfilePicture());
        employee.setPhoneNumber(dto.getPhoneNumber());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(department);
        return employeeMapper.toDto(employeeRepository.saveAndFlush(employee));
    }

    public void delete(Long id) {
        Employee employee = findEmployee(id);
        employee.setDeleted(true);
        employeeRepository.saveAndFlush(employee);
    }

    @Deprecated // use delete(); this removes the row for good
    public void hardDelete(Long id) {
        employeeRepository.delete(findEmployee(id));
    }

    // soft-deleted employees count as not found
    public Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .filter(employee -> !employee.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionMessages.EMPLOYEE_NOT_FOUND.formatted(id)));
    }

}
