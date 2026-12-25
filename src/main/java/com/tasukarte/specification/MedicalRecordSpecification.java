package com.tasukarte.specification;

import org.springframework.data.jpa.domain.Specification;

import com.tasukarte.medicalrecord.entity.MedicalRecord;
import com.tasukarte.patient.entity.Patient;

import jakarta.persistence.criteria.Join;

public class MedicalRecordSpecification {
	public static Specification<MedicalRecord> patientNameContains(
			String patientName
			){
		return (root, query, cb) -> {
			Join<MedicalRecord, Patient> patient =
					root.join("patient");
			return cb.like(
					patient.get("name"),
					"%" + patientName +"%"
				);
		};
	}
	
	public static Specification<MedicalRecord> continuingEquals(
			Boolean continuing
			){
		return (root, query, cb) -> {
			if (continuing == null) {
				return cb.conjunction();
			}
			
			if (continuing) {
				return cb.isNull(root.get("outcome"));
			} else {
				return cb.isNotNull(root.get("outcome"));
			}
		};
	}
	
	public static Specification<MedicalRecord> diseaseNameContains(
			String diseaseName
			) {
		return (root, query, cb) -> {
			return cb.like(
					root.get("diseaseName"),
					"%" + diseaseName +"%"
				);
		};
	}
	
	public static Specification<MedicalRecord> outcomeEquals(
			String outcome
			) {
		return (root, query, cb) -> {
			return cb.equal(
					root.get("outcome"),
					outcome
				);
		};
	}
}
