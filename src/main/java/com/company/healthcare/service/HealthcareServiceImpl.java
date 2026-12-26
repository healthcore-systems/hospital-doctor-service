package com.company.healthcare.service;

import com.company.healthcare.entity.*;
import com.company.healthcare.exception.ResourceNotFoundException;
import com.company.healthcare.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class HealthcareServiceImpl implements HealthcareService {

    private final HospitalRepository hospitals;
    private final DepartmentRepository departments;
    private final DoctorRepository doctors;

    public HealthcareServiceImpl(HospitalRepository h, DepartmentRepository d, DoctorRepository r) {
        hospitals = h;
        departments = d;
        doctors = r;
    }

    @Override
    @Transactional
    public Hospital createHospitalAndAssignDepartments(Hospital hospital, List<Department> assigned) {
        if (assigned == null || assigned.isEmpty()) {
            throw new IllegalArgumentException("At least one department must be assigned");
        }
        List<Long> ids = assigned.stream().map(Department::getId).toList();
        if (ids.stream().anyMatch(Objects::isNull)) {
            throw new ResourceNotFoundException("All departments must be persisted with valid IDs");
        }
        List<Department> persisted = departments.findAllById(ids);
        if (persisted.size() != new HashSet<>(ids).size()) {
            throw new ResourceNotFoundException("One or more departments not found");
        }

        hospital.setDepartments(new ArrayList<>(persisted));
        for (Department d : persisted) {
            if (!d.getHospitals().contains(hospital)) {
                d.getHospitals().add(hospital);
            }
        }
        return hospitals.save(hospital);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Department> getDepartmentsByHospitalId(Long id) {
        if (!hospitals.existsById(id)) {
            throw new ResourceNotFoundException("Hospital not found: " + id);
        }
        return hospitals.findDepartmentsByHospitalId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doctor> getDoctorsByDepartmentId(Long id) {
        if (!departments.existsById(id)) {
            throw new ResourceNotFoundException("Department not found: " + id);
        }
        return doctors.findByDepartment(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doctor> getDoctorsByExperienceAndDepartment(Integer exp, Long id) {
        if (exp == null || exp < 0) {
            throw new IllegalArgumentException("Experience must be non-negative");
        }
        if (!departments.existsById(id)) {
            throw new ResourceNotFoundException("Department not found: " + id);
        }
        return doctors.findExperienced(exp, id);
    }
}