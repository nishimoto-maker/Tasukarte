package com.tasukarte.hospital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tasukarte.hospital.entity.Hospital;

//病院リポジトリ
public interface HospitalRepository
		extends JpaRepository<Hospital, Integer> {

	// 病院名で部分一致検索
	List<Hospital> findByHospitalNameContaining(String hospitalName);

	// 削除済み・指定病院を除外して病院名で部分一致検索
	List<Hospital> findByHospitalNameContainingAndIsDeletedFalseAndHospitalIdNot(
			String hospitalName,
			Integer hospitalId);
}