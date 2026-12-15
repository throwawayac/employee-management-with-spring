package com.tu.employeemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tu.employeemanagement.dto.EmployeeDto;
import com.tu.employeemanagement.exception.ConflictException;
import com.tu.employeemanagement.exception.ResourceNotFoundException;
import com.tu.employeemanagement.mapper.EmployeeMapper;
import com.tu.employeemanagement.model.AppUser;
import com.tu.employeemanagement.model.Department;
import com.tu.employeemanagement.model.Employee;
import com.tu.employeemanagement.repository.AppUserRepository;
import com.tu.employeemanagement.repository.EmployeeRepository;

// same idea as DepartmentServiceTest. DepartmentService is a mock here too, so only EmployeeService's rules run
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentService departmentService;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void getByIdTreatsASoftDeletedEmployeeAsNotFound() {
        Employee deleted = Employee.builder().id(3L).isDeleted(true).build();
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(deleted));

        assertThatThrownBy(() -> employeeService.getById(3L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee 3 not found");
    }

    @Test
    void createLinksTheEmployeeToTheRequestedDepartment() {
        EmployeeDto request = johnDoe();
        Employee employee = new Employee();
        Department finance = Department.builder().id(1L).name("Finance").build();
        when(employeeMapper.toEntity(request)).thenReturn(employee);
        when(departmentService.findDepartment(1L)).thenReturn(finance);

        employeeService.create(request);

        // the mapper ignores the department, so the service has to look it up by departmentId and set it
        assertThat(employee.getDepartment()).isSameAs(finance);
        verify(employeeRepository).saveAndFlush(employee);
    }

    @Test
    void createRejectsAnEmailThatIsInUse() {
        when(employeeRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(johnDoe()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Employee email is already in use");
        verify(employeeRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsAPhoneNumberThatIsInUse() {
        when(employeeRepository.existsByPhoneNumber("+12025550101")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(johnDoe()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Employee phone number is already in use");
        verify(employeeRepository, never()).saveAndFlush(any());
    }

    @Test
    void createSkipsThePhoneCheckWhenThereIsNoPhoneNumber() {
        EmployeeDto request = johnDoe();
        request.setPhoneNumber(null);
        when(employeeMapper.toEntity(request)).thenReturn(new Employee());

        employeeService.create(request);

        // existsByPhoneNumber(null) would match every employee without a phone number
        verify(employeeRepository, never()).existsByPhoneNumber(any());
    }

    @Test
    void updateAcceptsTheEmployeesOwnEmailAndPhoneNumber() {
        Employee john = Employee.builder().id(1L).email("john.doe@example.com").phoneNumber("+12025550101").build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(john));

        employeeService.update(1L, johnDoe());

        // unchanged values aren't checked, otherwise they would count as duplicates of themselves
        verify(employeeRepository, never()).existsByEmail(any());
        verify(employeeRepository, never()).existsByPhoneNumber(any());
        verify(employeeRepository).saveAndFlush(john);
    }

    @Test
    void updateRejectsAnEmailThatIsInUse() {
        Employee john = Employee.builder().id(1L).email("john.doe@example.com").build();
        EmployeeDto request = johnDoe();
        request.setEmail("jane.smith@example.com");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(john));
        when(employeeRepository.existsByEmail("jane.smith@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.update(1L, request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Employee email is already in use");
        verify(employeeRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateRejectsAPhoneNumberThatIsInUse() {
        Employee john = Employee.builder().id(1L).email("john.doe@example.com").phoneNumber("+12025550101").build();
        EmployeeDto request = johnDoe();
        request.setPhoneNumber("+12025550102");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(john));
        when(employeeRepository.existsByPhoneNumber("+12025550102")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.update(1L, request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Employee phone number is already in use");
        verify(employeeRepository, never()).saveAndFlush(any());
    }

    @Test
    void getByUsernameReturnsTheEmployeeOfTheAccount() {
        Employee jane = Employee.builder().id(2L).email("jane.smith@example.com").build();
        EmployeeDto janeDto = new EmployeeDto();
        when(appUserRepository.findByUsername("jane"))
                .thenReturn(Optional.of(AppUser.builder().username("jane").employee(jane).build()));
        when(employeeMapper.toDto(jane)).thenReturn(janeDto);

        assertThat(employeeService.getByUsername("jane")).isSameAs(janeDto);
    }

    @Test
    void getByUsernameReturns404ForAnAccountWithoutAnEmployee() {
        when(appUserRepository.findByUsername("admin"))
                .thenReturn(Optional.of(AppUser.builder().username("admin").build())); // employee is null

        assertThatThrownBy(() -> employeeService.getByUsername("admin"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("No employee found for user 'admin'");
    }

    @Test
    void getByUsernameTreatsASoftDeletedEmployeeAsNotFound() {
        Employee deleted = Employee.builder().id(1L).isDeleted(true).build();
        when(appUserRepository.findByUsername("john"))
                .thenReturn(Optional.of(AppUser.builder().username("john").employee(deleted).build()));

        assertThatThrownBy(() -> employeeService.getByUsername("john"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("No employee found for user 'john'");
    }

    @Test
    void updateCopiesTheNewValuesOntoTheEmployee() {
        Employee john = Employee.builder()
                .id(1L)
                .firstName("Old")
                .lastName("Name")
                .profilePicture("https://old.example.com/photo.jpg")
                .email("old@example.com")
                .phoneNumber("+12025550000")
                .build();
        EmployeeDto request = johnDoe();
        request.setFirstName("Jane");
        request.setLastName("Smith");
        request.setProfilePicture("https://example.com/jane.jpg");
        request.setEmail("jane.smith@example.com");
        request.setPhoneNumber("+12025550102");
        Department finance = Department.builder().id(1L).name("Finance").build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(john));
        when(employeeRepository.existsByEmail("jane.smith@example.com")).thenReturn(false);
        when(employeeRepository.existsByPhoneNumber("+12025550102")).thenReturn(false);
        when(departmentService.findDepartment(1L)).thenReturn(finance);

        employeeService.update(1L, request);

        assertThat(john.getFirstName()).isEqualTo("Jane");
        assertThat(john.getLastName()).isEqualTo("Smith");
        assertThat(john.getProfilePicture()).isEqualTo("https://example.com/jane.jpg");
        assertThat(john.getEmail()).isEqualTo("jane.smith@example.com");
        assertThat(john.getPhoneNumber()).isEqualTo("+12025550102");
        assertThat(john.getDepartment()).isSameAs(finance);
        verify(employeeRepository).saveAndFlush(john);
    }

    // a valid request; each test changes only the field it's about
    private static EmployeeDto johnDoe() {
        EmployeeDto dto = new EmployeeDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john.doe@example.com");
        dto.setPhoneNumber("+12025550101");
        dto.setDepartmentId(1L);
        return dto;
    }

}
