package com.tasukarte.hospital.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.tasukarte.hospital.dto.HospitalEditDto;
import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.entity.HospitalBedType;
import com.tasukarte.hospital.service.HospitalService;

@Controller
public class HospitalEditController {

	// HospitalServiceを利用するための変数
	private final HospitalService hospitalService;

	// HospitalServiceを受け取るコンストラクタ
	public HospitalEditController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;
	}

	// 病院編集画面を表示する
	@GetMapping("/admin/hospital/{hospitalId}/edit")
	public String showHospitalEdit(
			@PathVariable Integer hospitalId,
			Model model) {

		Hospital hospital = hospitalService.getHospitalDetail(hospitalId);

		model.addAttribute("hospital", hospital);

		model.addAttribute("medicalDepartments",
				hospitalService.getAllMedicalDepartments());

		model.addAttribute("hospitalMedicalDepartments",
				hospitalService.getHospitalMedicalDepartments(hospitalId));

		model.addAttribute("bedTypes",
				hospitalService.getAllBedTypes());

		List<HospitalBedType> hospitalBedTypes = hospitalService.getHospitalBedTypes(hospitalId);

		Map<Integer, HospitalBedType> hospitalBedTypeMap = hospitalBedTypes.stream()
				.collect(Collectors.toMap(
						bedType -> bedType.getId().getBedTypeId(),
						bedType -> bedType));

		model.addAttribute("hospitalBedTypeMap", hospitalBedTypeMap);

		return "hospital/hospital-edit";
	}

	// 病院編集の確認画面を表示する
	@PostMapping("/admin/hospital/{hospitalId}/edit/confirm")
	public String showHospitalEditConfirm(
			@PathVariable Integer hospitalId,
			@ModelAttribute HospitalEditDto hospitalEditDto,
			Model model) {

		// 送信された編集内容
		model.addAttribute("hospitalEditDto", hospitalEditDto);

		// 病院ID
		model.addAttribute("hospitalId", hospitalId);

		// 診療科一覧
		model.addAttribute("medicalDepartments",
				hospitalService.getAllMedicalDepartments());

		// 病床種別一覧
		model.addAttribute("bedTypes",
				hospitalService.getAllBedTypes());

		return "hospital/hospital-edit-confirm";
	}

	// 確認画面から編集画面に戻る
	@PostMapping("/admin/hospital/{hospitalId}/edit")
	public String returnHospitalEdit(
			@PathVariable Integer hospitalId,
			@ModelAttribute HospitalEditDto hospitalEditDto,
			Model model) {

		// 病院情報
		Hospital hospital = hospitalService.getHospitalDetail(hospitalId);
		model.addAttribute("hospital", hospital);

		// 戻ってきた編集内容
		model.addAttribute("hospitalEditDto", hospitalEditDto);

		// 診療科一覧
		model.addAttribute("medicalDepartments",
				hospitalService.getAllMedicalDepartments());

		model.addAttribute("hospitalMedicalDepartments",
				hospitalService.getHospitalMedicalDepartments(hospitalId));

		// 病床種別一覧
		model.addAttribute("bedTypes",
				hospitalService.getAllBedTypes());

		// 病床情報
		List<HospitalBedType> hospitalBedTypes = hospitalService.getHospitalBedTypes(hospitalId);

		Map<Integer, HospitalBedType> hospitalBedTypeMap = hospitalBedTypes.stream()
				.collect(Collectors.toMap(
						bedType -> bedType.getId().getBedTypeId(),
						bedType -> bedType));

		model.addAttribute("hospitalBedTypeMap", hospitalBedTypeMap);

		return "hospital/hospital-edit";
	}
}