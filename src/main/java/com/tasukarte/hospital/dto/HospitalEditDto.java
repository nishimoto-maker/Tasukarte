package com.tasukarte.hospital.dto;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class HospitalEditDto {

	// 病院情報

	@NotBlank
	private String hospitalName;

	@NotBlank
	private String address;

	@NotBlank
	private String postCode;

	@NotBlank
	private String phoneNumber;

	@NotBlank
	private String hospitalDirectorName;

	@NotNull
	private LocalDate establishedDate;

	@NotBlank
	private String hospitalMail;

	// 診療科ID一覧
	private List<Integer> medicalDepartmentIds;

	// 病床種別IDごとの許可病床数
	@NotNull
	private Map<Integer, @NotNull @Min(0) Integer> authorizedBedCounts = new HashMap<>();

	// 病床種別IDごとの稼働病床数
	@NotNull
	private Map<Integer, @NotNull @Min(0) Integer> operationalBedCounts = new HashMap<>();

	// getter・setter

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