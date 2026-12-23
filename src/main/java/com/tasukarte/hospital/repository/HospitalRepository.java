
package com.tasukarte.hospital.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tasukarte.hospital.entity.Hospital;

// 病院リポジトリ
public interface HospitalRepository
		extends JpaRepository<Hospital, Integer> {

	// 病院名で部分一致検索
	List<Hospital> findByHospitalNameContaining(String hospitalName);

	// 削除済み・指定病院を除外して病院名で部分一致検索
	List<Hospital> findByHospitalNameContainingAndIsDeletedFalseAndHospitalIdNot(
			String hospitalName,
			Integer hospitalId);

	// 複数条件で病院を検索する
	@Query("SELECT h FROM Hospital h WHERE " +

	// 病院名（部分一致）
			"(:keyword IS NULL OR :keyword = '' " +
			"OR LOWER(h.hospitalName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +

			// 設立日（開始日）
			"AND (:establishedDateFrom IS NULL " +
			"OR h.establishedDate >= :establishedDateFrom) " +

			// 設立日（終了日）
			"AND (:establishedDateTo IS NULL " +
			"OR h.establishedDate <= :establishedDateTo) " +

			// 診療科（複数選択・OR検索）
			"AND (:hasDepartment = false OR EXISTS (" +
			"SELECT hmd.id FROM HospitalMedicalDepartment hmd " +
			"WHERE hmd.hospital = h " +
			"AND hmd.medicalDepartment.medicalDepartmentId " +
			"IN :medicalDepartmentIds)) " +

			// 許可病床数（病院全体の合計・最小値）
			"AND (:authorizedBedCountMin IS NULL OR " +
			"(SELECT COALESCE(SUM(hbt.authorizedBedCount), 0) " +
			"FROM HospitalBedType hbt WHERE hbt.hospital = h) " +
			">= :authorizedBedCountMin) " +

			// 許可病床数（病院全体の合計・最大値）
			"AND (:authorizedBedCountMax IS NULL OR " +
			"(SELECT COALESCE(SUM(hbt.authorizedBedCount), 0) " +
			"FROM HospitalBedType hbt WHERE hbt.hospital = h) " +
			"<= :authorizedBedCountMax) " +

			// 稼働病床数（病院全体の合計・最小値）
			"AND (:operationalBedCountMin IS NULL OR " +
			"(SELECT COALESCE(SUM(hbt.operationalBedCount), 0) " +
			"FROM HospitalBedType hbt WHERE hbt.hospital = h) " +
			">= :operationalBedCountMin) " +

			// 稼働病床数（病院全体の合計・最大値）
			"AND (:operationalBedCountMax IS NULL OR " +
			"(SELECT COALESCE(SUM(hbt.operationalBedCount), 0) " +
			"FROM HospitalBedType hbt WHERE hbt.hospital = h) " +
			"<= :operationalBedCountMax)")
	List<Hospital> searchByConditions(
			@Param("keyword") String keyword,
			@Param("establishedDateFrom") LocalDate establishedDateFrom,
			@Param("establishedDateTo") LocalDate establishedDateTo,
			@Param("hasDepartment") boolean hasDepartment,
			@Param("medicalDepartmentIds") List<Integer> medicalDepartmentIds,
			@Param("authorizedBedCountMin") Long authorizedBedCountMin,
			@Param("authorizedBedCountMax") Long authorizedBedCountMax,
			@Param("operationalBedCountMin") Long operationalBedCountMin,
			@Param("operationalBedCountMax") Long operationalBedCountMax);
}
