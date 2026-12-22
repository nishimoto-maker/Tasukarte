
package com.tasukarte.hospital.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class HospitalEditDto {

	// 病院情報
	private String hospitalName;
	private String address;
	private String postCode;
	private String phoneNumber;
	private String hospitalDirectorName;
	private LocalDate establishedDate;
	private String hospitalMail;

	// 診療科ID一覧
	private List<Integer> medicalDepartmentIds;

	// 病床種別IDごとの許可病床数
	private Map<Integer, Integer> authorizedBedCounts;

	// 病床種別IDごとの稼働病床数
	private Map<Integer, Integer> operationalBedCounts;

	public String getHospitalName() {
		return hospitalName;
	}

	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPostCode() {
		return postCode;
	}

	public void setPostCode(String postCode) {
		this.postCode = postCode;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getHospitalDirectorName() {
		return hospitalDirectorName;
	}

	public void setHospitalDirectorName(String hospitalDirectorName) {
		this.hospitalDirectorName = hospitalDirectorName;
	}

	public LocalDate getEstablishedDate() {
		return establishedDate;
	}

	public void setEstablishedDate(LocalDate establishedDate) {
		this.establishedDate = establishedDate;
	}

	public String getHospitalMail() {
		return hospitalMail;
	}

	public void setHospitalMail(String hospitalMail) {
		this.hospitalMail = hospitalMail;
	}

	public List<Integer> getMedicalDepartmentIds() {
		return medicalDepartmentIds;
	}

	public void setMedicalDepartmentIds(List<Integer> medicalDepartmentIds) {
		this.medicalDepartmentIds = medicalDepartmentIds;
	}

	public Map<Integer, Integer> getAuthorizedBedCounts() {
		return authorizedBedCounts;
	}

	public void setAuthorizedBedCounts(Map<Integer, Integer> authorizedBedCounts) {
		this.authorizedBedCounts = authorizedBedCounts;
	}

	public Map<Integer, Integer> getOperationalBedCounts() {
		return operationalBedCounts;
	}

	public void setOperationalBedCounts(Map<Integer, Integer> operationalBedCounts) {
		this.operationalBedCounts = operationalBedCounts;
	}
}
