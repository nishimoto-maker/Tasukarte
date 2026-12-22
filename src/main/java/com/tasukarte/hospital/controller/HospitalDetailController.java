package com.tasukarte.hospital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.service.HospitalService;

@Controller
public class HospitalDetailController {

	// HospitalServiceを利用するための変数
	private final HospitalService hospitalService;

	// HospitalServiceを受け取るコンストラクタ
	public HospitalDetailController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;
	}

	@GetMapping("/admin/hospital/{hospitalId}")
	public String showHospitalDetail(
			@PathVariable Integer hospitalId,
			Model model) {

		Hospital hospital = hospitalService.getHospitalDetail(hospitalId);

		model.addAttribute("hospital", hospital);

		return "hospital/hospital-detail";
	}

}