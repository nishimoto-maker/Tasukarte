package com.tasukarte.hospital.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.service.HospitalService;

@Controller
public class HospitalController {
	// HospitalServiceを利用するための変数
	private final HospitalService hospitalService;

	@GetMapping("/admin/hospital")
	public String showHospitalList(
			@RequestParam(required = false) String keyword,
			Model model) {

		// 検索条件に一致する病院情報を取得する
		List<Hospital> hospitals = hospitalService.searchHospitals(keyword);

		// 取得した病院情報を画面に渡す
		model.addAttribute("hospitals", hospitals);

		// 検索キーワードを画面に渡す
		model.addAttribute("keyword", keyword);

		return "hospital/hospital-list";
	}

	// HospitalServiceを受け取るコンストラクタ
	public HospitalController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;

	}
}
