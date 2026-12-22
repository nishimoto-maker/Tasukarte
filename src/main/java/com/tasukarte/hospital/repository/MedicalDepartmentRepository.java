
package com.tasukarte.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tasukarte.hospital.entity.MedicalDepartment;

public interface MedicalDepartmentRepository
		extends JpaRepository<MedicalDepartment, Integer> {
}
