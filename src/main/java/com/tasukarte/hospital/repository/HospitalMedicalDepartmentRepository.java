package com.tasukarte.hospital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tasukarte.hospital.entity.HospitalMedicalDepartment;
import com.tasukarte.hospital.entity.HospitalMedicalDepartmentId;

public interface HospitalMedicalDepartmentRepository
		extends JpaRepository<HospitalMedicalDepartment, HospitalMedicalDepartmentId> {

	List<HospitalMedicalDepartment> findByHospitalHospitalId(Integer hospitalId);

	// 指定した病院に紐づく診療科情報を削除する
	void deleteByHospitalHospitalId(Integer hospitalId);
}