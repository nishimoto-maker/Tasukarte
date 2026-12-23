
package com.tasukarte.hospital.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.tasukarte.common.security.LoginUser;
import com.tasukarte.hospital.dto.HospitalEditDto;
import com.tasukarte.hospital.entity.BedType;
import com.tasukarte.hospital.entity.Hospital;
import com.tasukarte.hospital.entity.HospitalBedType;
import com.tasukarte.hospital.entity.HospitalMedicalDepartment;
import com.tasukarte.hospital.service.HospitalService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class HospitalEditController {

	private final HospitalService hospitalService;

	public HospitalEditController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;
	}

	// 病院編集画面を表示する
	@GetMapping("/hospital/{hospitalId}/edit")
	public String showHospitalEdit(
			@PathVariable Integer hospitalId,
			Model model,
			HttpSession session,
			@AuthenticationPrincipal LoginUser loginUser) {

		// 院内システム管理者以外はTOP画面へ戻す
		if (!isHospitalAdmin(loginUser)) {
			return "redirect:/common/TOP";
		}

		// セッションから入力内容を取得する
		HospitalEditDto dto = (HospitalEditDto) session.getAttribute("hospitalEditDto");

		// 別の病院の入力内容であれば破棄する
		Integer sessionHospitalId = (Integer) session.getAttribute("hospitalEditHospitalId");

		if (dto == null || !hospitalId.equals(sessionHospitalId)) {
			dto = null;
			session.removeAttribute("hospitalEditDto");
			session.removeAttribute("hospitalEditHospitalId");
		}

		// 編集画面に必要な情報を取得する
		addEditModel(hospitalId, dto, model);

		return "hospital/hospital-edit";
	}

	// 病院編集の入力内容をチェックする
	@PostMapping("/hospital/{hospitalId}/validate")
	public String validateHospitalEdit(
			@PathVariable Integer hospitalId,
			@Valid @ModelAttribute("hospitalEditDto") HospitalEditDto dto,
			BindingResult result,
			Model model,
			HttpSession session,
			@AuthenticationPrincipal LoginUser loginUser) {

		// 院内システム管理者以外はTOP画面へ戻す
		if (!isHospitalAdmin(loginUser)) {
			return "redirect:/common/TOP";
		}

		// DTOの入力チェックでエラーがない場合
		if (!result.hasErrors()) {

			// 病床種別ごとに稼働病床数をチェックする
			for (Map.Entry<Integer, Integer> entry : dto.getOperationalBedCounts().entrySet()) {

				Integer bedTypeId = entry.getKey();
				Integer operationalBedCount = entry.getValue();

				// 対応する許可病床数を取得する
				Integer authorizedBedCount = dto.getAuthorizedBedCounts().getOrDefault(bedTypeId, 0);

				// 稼働病床数が許可病床数を超えている場合
				if (operationalBedCount > authorizedBedCount) {
					result.rejectValue(
							"operationalBedCounts",
							"invalid.operationalBedCounts",
							"稼働病床数は許可病床数以下にしてください。");
					break;
				}
			}
		}

		// 入力エラーがある場合
		if (result.hasErrors()) {

			// 入力内容をセッションに保存する
			session.setAttribute("hospitalEditDto", dto);
			session.setAttribute("hospitalEditHospitalId", hospitalId);

			// 編集画面に必要な情報を再設定する
			addEditModel(hospitalId, dto, model);

			return "hospital/hospital-edit";
		}

		// 入力内容をセッションに保存する
		session.setAttribute("hospitalEditDto", dto);
		session.setAttribute("hospitalEditHospitalId", hospitalId);

		// 確認画面表示処理へ進む
		return "forward:/hospital/" + hospitalId + "/confirm";
	}

	// 病院編集の確認画面を表示する
	@PostMapping("/hospital/{hospitalId}/confirm")
	public String showHospitalEditConfirm(
			@PathVariable Integer hospitalId,
			Model model,
			HttpSession session,
			@AuthenticationPrincipal LoginUser loginUser) {

		// 院内システム管理者以外はTOP画面へ戻す
		if (!isHospitalAdmin(loginUser)) {
			return "redirect:/common/TOP";
		}

		// セッションから入力内容を取得する
		HospitalEditDto dto = (HospitalEditDto) session.getAttribute("hospitalEditDto");

		Integer sessionHospitalId = (Integer) session.getAttribute("hospitalEditHospitalId");

		// セッションに入力内容がない場合
		if (dto == null || !hospitalId.equals(sessionHospitalId)) {
			return "redirect:/hospital/" + hospitalId + "/edit";
		}

		// 確認画面に表示する情報を渡す
		model.addAttribute("hospitalEditDto", dto);
		model.addAttribute("hospitalId", hospitalId);

		model.addAttribute(
				"medicalDepartments",
				hospitalService.getAllMedicalDepartments());

		model.addAttribute(
				"bedTypes",
				hospitalService.getAllBedTypes());

		return "hospital/hospital-edit-confirm";
	}

	// 病院情報を更新する
	@PostMapping("/hospital/{hospitalId}")
	public String updateHospital(
			@PathVariable Integer hospitalId,
			HttpSession session,
			@AuthenticationPrincipal LoginUser loginUser) {

		// 院内システム管理者以外はTOP画面へ戻す
		if (!isHospitalAdmin(loginUser)) {
			return "redirect:/common/TOP";
		}

		// セッションから入力内容を取得する
		HospitalEditDto dto = (HospitalEditDto) session.getAttribute("hospitalEditDto");

		Integer sessionHospitalId = (Integer) session.getAttribute("hospitalEditHospitalId");

		// セッションに入力内容がない場合
		if (dto == null || !hospitalId.equals(sessionHospitalId)) {
			return "redirect:/hospital/" + hospitalId + "/edit";
		}

		// 病院情報を更新する
		hospitalService.updateHospitalAll(hospitalId, dto);

		// 更新後は入力内容をセッションから削除する
		session.removeAttribute("hospitalEditDto");
		session.removeAttribute("hospitalEditHospitalId");

		// 編集完了画面へ遷移する
		return "redirect:/hospital/" + hospitalId + "/edit/complete";
	}

	// 病院編集完了画面を表示する
	@GetMapping("/hospital/{hospitalId}/edit/complete")
	public String showHospitalEditComplete(
			@PathVariable Integer hospitalId,
			Model model,
			@AuthenticationPrincipal LoginUser loginUser) {

		// 院内システム管理者以外はTOP画面へ戻す
		if (!isHospitalAdmin(loginUser)) {
			return "redirect:/common/TOP";
		}

		model.addAttribute("hospitalId", hospitalId);

		return "hospital/hospital-edit-complete";
	}

	// 院内システム管理者かどうかを確認する
	private boolean isHospitalAdmin(LoginUser loginUser) {
		return loginUser != null && Integer.valueOf(2).equals(loginUser.getRoleId());
	}

	// 編集画面に必要な情報をModelに設定する
	private void addEditModel(
			Integer hospitalId,
			HospitalEditDto dto,
			Model model) {

		// 病院情報を取得する
		Hospital hospital = hospitalService.getHospitalDetail(hospitalId);
		model.addAttribute("hospital", hospital);

		// 診療科一覧を取得する
		model.addAttribute(
				"medicalDepartments",
				hospitalService.getAllMedicalDepartments());

		// 病院に紐づく診療科を取得する
		List<HospitalMedicalDepartment> hospitalMedicalDepartments = hospitalService
				.getHospitalMedicalDepartments(hospitalId);

		model.addAttribute(
				"hospitalMedicalDepartments",
				hospitalMedicalDepartments);

		// 病床種別一覧を取得する
		List<BedType> bedTypes = hospitalService.getAllBedTypes();
		model.addAttribute("bedTypes", bedTypes);

		// 病院に紐づく病床情報を取得する
		List<HospitalBedType> hospitalBedTypes = hospitalService.getHospitalBedTypes(hospitalId);

		// 病床種別IDをキーにしてMapに変換する
		Map<Integer, HospitalBedType> hospitalBedTypeMap = hospitalBedTypes.stream()
				.collect(Collectors.toMap(
						bedType -> bedType.getId().getBedTypeId(),
						bedType -> bedType));

		model.addAttribute("hospitalBedTypeMap", hospitalBedTypeMap);

		// DTOがない場合は初回表示用のDTOを作成する
		if (dto == null) {

			dto = new HospitalEditDto();

			// 病院情報をDTOに設定する
			dto.setHospitalName(hospital.getHospitalName());
			dto.setAddress(hospital.getAddress());
			dto.setPostCode(hospital.getPostCode());
			dto.setPhoneNumber(hospital.getPhoneNumber());
			dto.setHospitalDirectorName(hospital.getHospitalDirectorName());
			dto.setEstablishedDate(hospital.getEstablishedDate());
			dto.setHospitalMail(hospital.getHospitalMail());

			// 診療科ID一覧をDTOに設定する
			List<Integer> medicalDepartmentIds = hospitalMedicalDepartments.stream()
					.map(link -> link.getMedicalDepartment()
							.getMedicalDepartmentId())
					.collect(Collectors.toList());

			dto.setMedicalDepartmentIds(medicalDepartmentIds);

			// 病床数をDTOに設定する
			Map<Integer, Integer> authorizedBedCounts = new HashMap<>();
			Map<Integer, Integer> operationalBedCounts = new HashMap<>();

			for (BedType bedType : bedTypes) {

				Integer bedTypeId = bedType.getBedTypeId();

				HospitalBedType hospitalBedType = hospitalBedTypeMap.get(bedTypeId);

				if (hospitalBedType == null) {
					authorizedBedCounts.put(bedTypeId, 0);
					operationalBedCounts.put(bedTypeId, 0);
				} else {
					authorizedBedCounts.put(
							bedTypeId,
							hospitalBedType.getAuthorizedBedCount());

					operationalBedCounts.put(
							bedTypeId,
							hospitalBedType.getOperationalBedCount());
				}
			}

			dto.setAuthorizedBedCounts(authorizedBedCounts);
			dto.setOperationalBedCounts(operationalBedCounts);
		}

		// DTOを画面に渡す
		model.addAttribute("hospitalEditDto", dto);
	}
}
