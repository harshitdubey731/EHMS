package com.employeehub.specification;

import com.employeehub.entity.Employee;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class EmployeeSpecification {

    public static Specification<Employee> filterEmployees(
            String department,
            Double minSalary,
            Double maxSalary,
            LocalDate minDoj,
            LocalDate maxDoj) {

        return (root, query, criteriaBuilder) -> {
            var predicate = criteriaBuilder.conjunction();

            if (department != null && !department.isBlank()) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.equal(root.get("department"), department.trim()));
            }

            if (minSalary != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.ge(root.get("salary"), minSalary));
            }

            if (maxSalary != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.le(root.get("salary"), maxSalary));
            }

            if (minDoj != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.greaterThanOrEqualTo(root.get("dateOfJoining"), minDoj));
            }

            if (maxDoj != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.lessThanOrEqualTo(root.get("dateOfJoining"), maxDoj));
            }

            return predicate;
        };
    }

    public static Specification<Employee> searchEmployees(
            String department,
            String name,
            String email) {

        return (root, query, criteriaBuilder) -> {
            var predicate = criteriaBuilder.conjunction();

            if (department != null && !department.isBlank()) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("department")), 
                                "%" + department.trim().toLowerCase() + "%"));
            }

            if (name != null && !name.isBlank()) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), 
                                "%" + name.trim().toLowerCase() + "%"));
            }

            if (email != null && !email.isBlank()) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), 
                                "%" + email.trim().toLowerCase() + "%"));
            }

            return predicate;
        };
    }
}
