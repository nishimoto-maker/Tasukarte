
package com.tasukarte.hospital.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.tasukarte.common.security.LoginUser;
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

	// 病院詳細画面
	@GetMapping("/hospital/{hospitalId}")
	public String showHospitalDetail(
			@PathVariable Integer hospitalId,
			@AuthenticationPrincipal LoginUser loginUser,
			Model model) {

		Hospital hospital = hospitalService.getHospitalDetail(hospitalId);

		model.addAttribute("hospital", hospital);
		model.addAttribute("loginUser", loginUser);

		return "hospital/hospital-detail";
	}
}
