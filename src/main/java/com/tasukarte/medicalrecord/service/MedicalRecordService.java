package com.tasukarte.medicalrecord.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.tasukarte.common.security.LoginUser;
import com.tasukarte.medicalrecord.dto.MedicalRecordRegisterDto;
import com.tasukarte.medicalrecord.dto.MedicalRecordSearchDto;
import com.tasukarte.medicalrecord.entity.MedicalRecord;
import com.tasukarte.medicalrecord.repository.MedicalRecordRepository;
import com.tasukarte.patient.entity.Patient;
import com.tasukarte.patient.repository.PatientRepository;
import com.tasukarte.specification.MedicalRecordSpecification;
import com.tasukarte.staff.repository.StaffRepository;

@Service
public class MedicalRecordService {
	// 必要なRepositoryを持つためのフィールドを定義
	private MedicalRecordRepository medicalRecordRepository;
	private StaffRepository staffRepository;
	private PatientRepository patientRepository;
	
	// コンストラクタで注入
	public MedicalRecordService (
			MedicalRecordRepository medicalRecordRepository,
			StaffRepository staffRepository,
			PatientRepository patientReposity
			) {
		this.medicalRecordRepository = medicalRecordRepository;
		this.staffRepository = staffRepository;
		this.patientRepository = patientReposity;
		}
	
	// 【診療情報管理トップ】で患者名検索した結果を返す
	public List<Patient> searchPatientsByName(
			LoginUser loginUser,
			String searchPatientName
			) {
		return patientRepository.findByNameContainingAndHospital_HospitalId(
				searchPatientName,
				loginUser.getHospitalId()
				);
	}
	
	// 【患者情報照会・登録内容選択】で表示する患者を取得
	public Patient findPatientById(
			LoginUser loginUser,
			Integer patientId) {
		return patientRepository.findByIdAndHospital_HospitalId(
				loginUser.getHospitalId(),
				patientId
				);
	}
	
	// 診療記録の登録
	public void registerMedicalRecord(
			LoginUser loginUser,
			MedicalRecordRegisterDto medicalRecordRegisterDto,
			Integer patientId
			) {
		MedicalRecord medicalRecord = new MedicalRecord();
		
		medicalRecord.setPatient(patientRepository.findById(patientId).orElse(null));
		medicalRecord.setStaff(staffRepository.findById(loginUser.getStaffId()).orElse(null));
		medicalRecord.setDiseaseName(medicalRecordRegisterDto.getDiseaseName());
		medicalRecord.setOutcome(medicalRecordRegisterDto.getOutcome());
		medicalRecord.setOutcomeDate(medicalRecordRegisterDto.getOutcomeDate());
		medicalRecord.setProgressS(medicalRecordRegisterDto.getProgressS());
		medicalRecord.setProgressO(medicalRecordRegisterDto.getProgressO());
		medicalRecord.setProgressA(medicalRecordRegisterDto.getProgressA());
		medicalRecord.setProgressP(medicalRecordRegisterDto.getProgressP());
		medicalRecord.setProcedure(medicalRecordRegisterDto.getProcedure());
		medicalRecord.setFollowUpDate(medicalRecordRegisterDto.getFollowUpDate());
		medicalRecord.setHasPrescription(medicalRecordRegisterDto.isHasPrescription());
		
		medicalRecordRepository.save(medicalRecord);
	}
	
	// 指定された条件で検索
	// 患者氏名、診察状況、傷病名、転帰状況で検索
	// Specification作って条件組み立てる
	// Sortで記録日の降順にするのと、
	// ログインユーザーが所属する病院と、
	// 記録の担当医師が所属する病院が一致するデータのみ取得する
	public List<MedicalRecord> searchMedicalRecords(
			MedicalRecordSearchDto searchDto
			) {
		
		Specification<MedicalRecord> spec = Specification.unrestricted();
		
		// 患者氏名
		if (searchDto.getPatientName() != null
				&& !searchDto.getPatientName().isBlank()) {
			spec = spec.and(
						MedicalRecordSpecification.patientNameContains(
								searchDto.getPatientName()
								)
					);
		}
		
		// 診察状況
		if (searchDto.getMedicalTreatmentStatus() != null) {
			spec = spec.and(
						MedicalRecordSpecification.continuingEquals(
									searchDto.getMedicalTreatmentStatus()
								)
					);
		}
		
		// 傷病名
		if (searchDto.getDiseaseName() != null
				&& !searchDto.getDiseaseName().isBlank()) {
			spec = spec.and(
						MedicalRecordSpecification.diseaseNameContains(
									searchDto.getDiseaseName()
								)
					);
		}
		
		// 転帰状況
		if (searchDto.getOutcome() != null
				&& !searchDto.getOutcome().isBlank()) {
			spec = spec.and(
						MedicalRecordSpecification.outcomeEquals(
									searchDto.getOutcome()
								)
					);
		}
		return medicalRecordRepository.findAll(
				spec,
				Sort.by(Sort.Direction.DESC, "medicalRecordDate")
		);
	}
	
	// IDで診療記録を1件取得
	public MedicalRecord findMedicalRecordById(
			Integer medicalRecordId
			) {
		return medicalRecordRepository
				.findById(medicalRecordId)
				.orElse(null);
	}
	
	// IDで検索取得した診療記録を登録DTOに詰め替えて渡す
	public MedicalRecordRegisterDto findMedicalRecordRegisterDtoById(Integer recordId) {
		MedicalRecord mr = findMedicalRecordById(recordId);
		
		MedicalRecordRegisterDto dto = new MedicalRecordRegisterDto();
		
		dto.setMedicalRecordId(recordId);
		dto.setDiseaseName(mr.getDiseaseName());
		dto.setOutcome(mr.getOutcome());
		dto.setOutcomeDate(mr.getOutcomeDate());
		dto.setProgressS(mr.getProgressS());
		dto.setProgressO(mr.getProgressO());
		dto.setProgressA(mr.getProgressA());
		dto.setProgressP(mr.getProgressP());
		dto.setProcedure(mr.getProcedure());
		dto.setFollowUpDate(mr.getFollowUpDate());
		dto.setHasPrescription(mr.isHasPrescription());
		
		return dto;
	}
	
	// 指定した患者に関連する記録を診療記録日の降順で取得
	public List<MedicalRecord> findPatientRecords(
			Integer patientId
			) {
		return medicalRecordRepository
					.findByPatientIdOrderByMedicalRecordDateDesc(patientId);
	}
	
	// 診療記録の更新を保存
	public void updateMedicalRecord(
			LoginUser loginUser,
			MedicalRecordRegisterDto medicalRecordRegisterDto,
			Integer recordId
			) {
		// 更新対象のMedicalRecordを取得
		MedicalRecord medicalRecord =
				findMedicalRecordById(recordId);
		
		// DTOの値をEntityに反映
		medicalRecord.setDiseaseName(medicalRecordRegisterDto.getDiseaseName());
		medicalRecord.setOutcome(medicalRecordRegisterDto.getOutcome());
		medicalRecord.setOutcomeDate(medicalRecordRegisterDto.getOutcomeDate());
		medicalRecord.setProgressS(medicalRecordRegisterDto.getProgressS());
		medicalRecord.setProgressO(medicalRecordRegisterDto.getProgressO());
		medicalRecord.setProgressA(medicalRecordRegisterDto.getProgressA());
		medicalRecord.setProgressP(medicalRecordRegisterDto.getProgressP());
		medicalRecord.setProcedure(medicalRecordRegisterDto.getProcedure());
		medicalRecord.setFollowUpDate(medicalRecordRegisterDto.getFollowUpDate());
		medicalRecord.setHasPrescription(medicalRecordRegisterDto.isHasPrescription());
		
		// DBに保存
		medicalRecordRepository.save(medicalRecord);
	}
}