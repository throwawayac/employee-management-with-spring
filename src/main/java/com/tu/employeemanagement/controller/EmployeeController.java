package com.tu.employeemanagement.controller;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.tu.employeemanagement.dto.EmployeeDto;
import com.tu.employeemanagement.misc.EmployeeManagementConstants.Paging;
import com.tu.employeemanagement.service.EmployeeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping // GET /api/employees
    public PagedModel<EmployeeDto> getAll(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String namePattern,
            // sort = "id": without an ORDER BY, PostgreSQL may return the rows in a different order on each request,
            // so pages could repeat or skip employees
            @ParameterObject @PageableDefault(size = Paging.DEFAULT_PAGE_SIZE, sort = "id") Pageable pageable) {
        return new PagedModel<>(employeeService.getAll(departmentId, namePattern, pageable));
    }

    // the logged-in user's own employee; 404 for an account that isn't an employee, like admin. Spring MVC fills in
    // authentication: who Spring Security logged in for this request. A fixed path like "/me" wins over "/{id}",
    // which would otherwise try to read "me" as a number
    @GetMapping("/me") // GET /api/employees/me
    public EmployeeDto getMe(Authentication authentication) {
        return employeeService.getByUsername(authentication.getName());
    }

    @GetMapping("/{id}") // GET /api/employees/1
    public EmployeeDto getById(@PathVariable Long id) {
        return employeeService.getById(id);
    }

    @PostMapping // POST /api/employees
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDto create(@Valid @RequestBody EmployeeDto dto) {
        return employeeService.create(dto);
    }

    @PutMapping("/{id}") // PUT /api/employees/1
    public EmployeeDto update(@PathVariable Long id, @Valid @RequestBody EmployeeDto dto) {
        return employeeService.update(id, dto);
    }

    @DeleteMapping("/{id}") // DELETE /api/employees/1 (soft delete: the row stays, marked as deleted)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeeService.delete(id);
    }

    @Deprecated // use the soft delete above; this removes the row for good
    @DeleteMapping("/hard-delete/{id}") // DELETE /api/employees/hard-delete/1
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hardDelete(@PathVariable Long id)
    {
        employeeService.hardDelete(id);
    }

}
