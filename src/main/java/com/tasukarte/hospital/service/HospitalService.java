
package com.tasukarte.hospital.service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tasukarte.hospital.dto.HospitalEditDto;
import com.tasukarte.hospital.entity.BedType;
import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.entity.HospitalBedType;
import com.tasukarte.hospital.entity.HospitalBedTypeId;
import com.tasukarte.hospital.entity.HospitalMedicalDepartment;
import com.tasukarte.hospital.entity.HospitalMedicalDepartmentId;
import com.tasukarte.hospital.entity.MedicalDepartment;
import com.tasukarte.hospital.repository.BedTypeRepository;
import com.tasukarte.hospital.repository.HospitalBedTypeRepository;
import com.tasukarte.hospital.repository.HospitalMedicalDepartmentRepository;
import com.tasukarte.hospital.repository.HospitalRepository;
import com.tasukarte.hospital.repository.MedicalDepartmentRepository;

// 病院情報に関する処理を担当するService
@Service
public class HospitalService {

	// Repositoryを利用するための変数
	private final HospitalRepository hospitalRepository;
	private final MedicalDepartmentRepository medicalDepartmentRepository;
	private final HospitalMedicalDepartmentRepository hospitalMedicalDepartmentRepository;
	private final BedTypeRepository bedTypeRepository;
	private final HospitalBedTypeRepository hospitalBedTypeRepository;

	// Repositoryを受け取るコンストラクタ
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

	// 病院名で検索する（従来の呼び出しにも対応）
	public List<Hospital> searchHospitals(String keyword) {

		return searchHospitals(
				keyword,
				null,
				null,
				null,
				null,
				null,
				null,
				null);
	}

	// 複数条件で病院を検索する
	public List<Hospital> searchHospitals(
			String keyword,
			LocalDate establishedDateFrom,
			LocalDate establishedDateTo,
			List<Integer> medicalDepartmentIds,
			Long authorizedBedCountMin,
			Long authorizedBedCountMax,
			Long operationalBedCountMin,
			Long operationalBedCountMax) {

		// 診療科が選択されているか確認する
		boolean hasDepartment = medicalDepartmentIds != null
				&& !medicalDepartmentIds.isEmpty();

		// 診療科が未選択の場合はダミーのIDを渡す
		// 空のリストをIN句に渡すことを避ける
		List<Integer> safeDepartmentIds = hasDepartment
				? medicalDepartmentIds
				: Collections.singletonList(-1);

		// Repositoryの複数条件検索を呼び出す
		return hospitalRepository.searchByConditions(
				keyword,
				establishedDateFrom,
				establishedDateTo,
				hasDepartment,
				safeDepartmentIds,
				authorizedBedCountMin,
				authorizedBedCountMax,
				operationalBedCountMin,
				operationalBedCountMax);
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

	// 病院の基本情報を更新する
	public void updateHospital(Integer hospitalId, HospitalEditDto dto) {

		// 更新対象の病院情報を取得する
		Hospital hospital = getHospitalDetail(hospitalId);

		// 病院名を更新する
		hospital.setHospitalName(dto.getHospitalName());

		// 住所を更新する
		hospital.setAddress(dto.getAddress());

		// 郵便番号を更新する
		hospital.setPostCode(dto.getPostCode());

		// 電話番号を更新する
		hospital.setPhoneNumber(dto.getPhoneNumber());

		// 病院長名を更新する
		hospital.setHospitalDirectorName(dto.getHospitalDirectorName());

		// 設立日を更新する
		hospital.setEstablishedDate(dto.getEstablishedDate());

		// メールアドレスを更新する
		hospital.setHospitalMail(dto.getHospitalMail());

		// 更新した病院情報を保存する
		hospitalRepository.save(hospital);
	}

	// 病院に紐づく診療科情報を更新する
	public void updateHospitalMedicalDepartments(Integer hospitalId, HospitalEditDto dto) {

		// 更新対象の病院を取得する
		Hospital hospital = getHospitalDetail(hospitalId);

		// 診療科が選択されていない場合
		if (dto.getMedicalDepartmentIds() == null) {
			hospitalMedicalDepartmentRepository.deleteByHospitalHospitalId(hospitalId);
			return;
		}

		// 選択された診療科IDから診療科Entityを取得する
		List<MedicalDepartment> medicalDepartments = medicalDepartmentRepository
				.findAllById(dto.getMedicalDepartmentIds());

		// 送信されたIDがすべて存在するか確認する
		if (medicalDepartments.size() != new HashSet<>(dto.getMedicalDepartmentIds()).size()) {
			throw new IllegalArgumentException("存在しない診療科が指定されています。");
		}

		// 既存の診療科情報を削除する
		hospitalMedicalDepartmentRepository.deleteByHospitalHospitalId(hospitalId);

		// 新しい診療科情報を保存する
		for (MedicalDepartment medicalDepartment : medicalDepartments) {

			// 中間Entityを作成する
			HospitalMedicalDepartment hospitalMedicalDepartment = new HospitalMedicalDepartment();

			// 複合主キーを設定する
			hospitalMedicalDepartment.setId(
					new HospitalMedicalDepartmentId(
							hospitalId,
							medicalDepartment.getMedicalDepartmentId()));

			// 病院Entityを関連付ける
			hospitalMedicalDepartment.setHospital(hospital);

			// 診療科Entityを関連付ける
			hospitalMedicalDepartment.setMedicalDepartment(medicalDepartment);

			// 中間Entityを保存する
			hospitalMedicalDepartmentRepository.save(hospitalMedicalDepartment);
		}
	}

	// 病院に紐づく病床情報を更新する
	public void updateHospitalBedTypes(Integer hospitalId, HospitalEditDto dto) {

		// 更新対象の病院を取得する
		Hospital hospital = getHospitalDetail(hospitalId);

		// 病床数Mapを取得する（nullの場合は空のMapを使用する）
		Map<Integer, Integer> authorizedBedCounts = dto.getAuthorizedBedCounts() != null
				? dto.getAuthorizedBedCounts()
				: Collections.emptyMap();

		Map<Integer, Integer> operationalBedCounts = dto.getOperationalBedCounts() != null
				? dto.getOperationalBedCounts()
				: Collections.emptyMap();

		// 既存の病床情報を削除する
		hospitalBedTypeRepository.deleteByHospitalHospitalId(hospitalId);

		// 病床種別一覧を取得する
		List<BedType> bedTypes = bedTypeRepository.findAll();

		// 病床種別ごとに情報を登録する
		for (BedType bedType : bedTypes) {

			// 病床種別IDを取得する
			Integer bedTypeId = bedType.getBedTypeId();

			// 許可病床数を取得する
			Integer authorizedBedCount = authorizedBedCounts.getOrDefault(bedTypeId, 0);

			// 稼働病床数を取得する
			Integer operationalBedCount = operationalBedCounts.getOrDefault(bedTypeId, 0);

			// 中間Entityを作成する
			HospitalBedType hospitalBedType = new HospitalBedType();

			// 複合主キーを設定する
			hospitalBedType.setId(
					new HospitalBedTypeId(hospitalId, bedTypeId));

			// 病院Entityを関連付ける
			hospitalBedType.setHospital(hospital);

			// 病床種別Entityを関連付ける
			hospitalBedType.setBedType(bedType);

			// 許可病床数を設定する
			hospitalBedType.setAuthorizedBedCount(authorizedBedCount);

			// 稼働病床数を設定する
			hospitalBedType.setOperationalBedCount(operationalBedCount);

			// 中間Entityを保存する
			hospitalBedTypeRepository.save(hospitalBedType);
		}
	}

	// 病院情報をまとめて更新する
	@Transactional
	public void updateHospitalAll(Integer hospitalId, HospitalEditDto dto) {

		// 病院の基本情報を更新する
		updateHospital(hospitalId, dto);

		// 診療科情報を更新する
		updateHospitalMedicalDepartments(hospitalId, dto);

		// 病床情報を更新する
		updateHospitalBedTypes(hospitalId, dto);
	}
}
