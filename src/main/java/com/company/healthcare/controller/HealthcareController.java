package com.company.healthcare.controller;

import com.company.healthcare.dto.CreateHospitalRequest;
import com.company.healthcare.entity.*;
import com.company.healthcare.exception.ResourceNotFoundException;
import com.company.healthcare.repository.DepartmentRepository;
import com.company.healthcare.service.HealthcareService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class HealthcareController {

    @Autowired
    private HealthcareService service;

    @Autowired
    private DepartmentRepository departments;

    @PostMapping("/hospitals")
    public ResponseEntity<Hospital> create(@Valid @RequestBody CreateHospitalRequest request) {
        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(request.getDepartmentIds()));
        List<Department> found = departments.findAllById(uniqueIds);
        if (found.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException("One or more departments not found");
        }
        Hospital hospital = new Hospital();
        hospital.setName(request.getName());
        Hospital saved = service.createHospitalAndAssignDepartments(hospital, found);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/hospitals/{hospitalId}/departments")
    public List<Department> departments(@PathVariable Long hospitalId) {
        return service.getDepartmentsByHospitalId(hospitalId);
    }

    @GetMapping("/departments/{departmentId}/doctors")
    public List<Doctor> doctors(@PathVariable Long departmentId) {
        return service.getDoctorsByDepartmentId(departmentId);
    }

    @GetMapping("/departments/{departmentId}/doctors/experience")
    public List<Doctor> experienced(@PathVariable Long departmentId,
                                    @RequestParam Integer yearsOfExperience) {
        return service.getDoctorsByExperienceAndDepartment(yearsOfExperience, departmentId);
    }
}