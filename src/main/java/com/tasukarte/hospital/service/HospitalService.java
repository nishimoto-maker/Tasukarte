package com.tasukarte.hospital.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.tasukarte.hospital.entity.BedType;
import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.entity.HospitalBedType;
import com.tasukarte.hospital.entity.HospitalMedicalDepartment;
import com.tasukarte.hospital.entity.MedicalDepartment;
import com.tasukarte.hospital.repository.BedTypeRepository;
import com.tasukarte.hospital.repository.HospitalBedTypeRepository;
import com.tasukarte.hospital.repository.HospitalMedicalDepartmentRepository;
import com.tasukarte.hospital.repository.HospitalRepository;
import com.tasukarte.hospital.repository.MedicalDepartmentRepository;

// 病院情報に関する処理を担当するService
@Service
public class HospitalService {

	// HospitalRepositoryを利用するための変数
	private final HospitalRepository hospitalRepository;
	private final MedicalDepartmentRepository medicalDepartmentRepository;
	private final HospitalMedicalDepartmentRepository hospitalMedicalDepartmentRepository;
	private final BedTypeRepository bedTypeRepository;
	private final HospitalBedTypeRepository hospitalBedTypeRepository;

	// HospitalRepositoryを受け取るコンストラクタ
	public HospitalService(
			HospitalRepository hospitalRepository,
			MedicalDepartmentRepository medicalDepartmentRepository,
			HospitalMedicalDepartmentRepository hospitalMedicalDepartmentRepository,
			BedTypeRepository bedTypeRepository,
			HospitalBedTypeRepository hospitalBedTypeRepository) {

		this.hospitalRepository = hospitalRepository;
		this.medicalDepartmentRepository = medicalDepartmentRepository;
		this.hospitalMedicalDepartmentRepository = hospitalMedicalDepartmentRepository;
		this.bedTypeRepository = bedTypeRepository;
		this.hospitalBedTypeRepository = hospitalBedTypeRepository;
	}

	// 病院情報を全件取得する
	public List<Hospital> getAllHospitals() {
		return hospitalRepository.findAll();
	}

	// 病院名で検索する
	public List<Hospital> searchHospitals(String keyword) {

		// キーワードが未入力の場合は全件取得する
		if (keyword == null || keyword.isBlank()) {
			return getAllHospitals();
		}

		// 病院名の部分一致検索を行う
		return hospitalRepository.findByHospitalNameContaining(keyword);
	}

	// 病院詳細情報を取得する
	public Hospital getHospitalDetail(Integer hospitalId) {
		return hospitalRepository.findById(hospitalId)
				.orElseThrow(() -> new IllegalStateException("病院情報が見つかりません。"));
	}

	// 診療科一覧を取得する
	public List<MedicalDepartment> getAllMedicalDepartments() {
		return medicalDepartmentRepository.findAll();
	}

	// 病院に紐付いている診療科を取得する
	public List<HospitalMedicalDepartment> getHospitalMedicalDepartments(Integer hospitalId) {
		return hospitalMedicalDepartmentRepository.findByHospitalHospitalId(hospitalId);
	}

	// 病床種別一覧を取得する
	public List<BedType> getAllBedTypes() {
		return bedTypeRepository.findAll();
	}

	// 病院に紐付いている病床情報を取得する
	public List<HospitalBedType> getHospitalBedTypes(Integer hospitalId) {
		return hospitalBedTypeRepository.findByHospitalHospitalId(hospitalId);
	}
}