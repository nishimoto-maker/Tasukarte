package com.tasukarte.hospital.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.service.HospitalService;

@Controller
public class HospitalController {

	private final HospitalService hospitalService;

	public HospitalController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;
	}

	@GetMapping("/hospital/search")
	public String showHospitalList(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate establishedDateFrom,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate establishedDateTo,
			@RequestParam(required = false) List<Integer> medicalDepartmentIds,
			@RequestParam(required = false) Long authorizedBedCountMin,
			@RequestParam(required = false) Long authorizedBedCountMax,
			@RequestParam(required = false) Long operationalBedCountMin,
			@RequestParam(required = false) Long operationalBedCountMax,
			Model model) {

		// 入力された検索条件を画面に保持する
		model.addAttribute("keyword", keyword);
		model.addAttribute("establishedDateFrom", establishedDateFrom);
		model.addAttribute("establishedDateTo", establishedDateTo);
		model.addAttribute("medicalDepartmentIds", medicalDepartmentIds);
		model.addAttribute("authorizedBedCountMin", authorizedBedCountMin);
		model.addAttribute("authorizedBedCountMax", authorizedBedCountMax);
		model.addAttribute("operationalBedCountMin", operationalBedCountMin);
		model.addAttribute("operationalBedCountMax", operationalBedCountMax);
		model.addAttribute("medicalDepartments",
				hospitalService.getAllMedicalDepartments());

		// 設立日の入力チェック
		if (establishedDateFrom != null
				&& establishedDateTo != null
				&& establishedDateFrom.isAfter(establishedDateTo)) {
			model.addAttribute("errorMessage",
					"設立日の開始日は終了日以前の日付を指定してください。");
		}

		// 許可病床数の入力チェック
		else if (authorizedBedCountMin != null
				&& authorizedBedCountMax != null
				&& authorizedBedCountMin > authorizedBedCountMax) {
			model.addAttribute("errorMessage",
					"許可病床数の最小値は最大値以下にしてください。");
		}

		// 稼働病床数の入力チェック
		else if (operationalBedCountMin != null
				&& operationalBedCountMax != null
				&& operationalBedCountMin > operationalBedCountMax) {
			model.addAttribute("errorMessage",
					"稼働病床数の最小値は最大値以下にしてください。");
		}

		// 入力エラーがある場合は検索しない
		else {
			List<Hospital> hospitals = hospitalService.searchHospitals(
					keyword,
					establishedDateFrom,
					establishedDateTo,
					medicalDepartmentIds,
					authorizedBedCountMin,
					authorizedBedCountMax,
					operationalBedCountMin,
					operationalBedCountMax);

			model.addAttribute("hospitals", hospitals);
		}

		return "hospital/hospital-list";
	}
}