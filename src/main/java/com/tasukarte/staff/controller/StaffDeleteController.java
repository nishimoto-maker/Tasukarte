package com.tasukarte.staff.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.tasukarte.common.security.LoginUser;
import com.tasukarte.staff.dto.StaffDetailDto;
import com.tasukarte.staff.service.StaffService;

// 職員削除に関する画面制御を担当するController
@Controller
public class StaffDeleteController {

	// 職員情報の処理を担当するService
	private final StaffService staffService;

	// コンストラクタでStaffServiceを受け取る
	public StaffDeleteController(StaffService staffService) {
		this.staffService = staffService;
	}

	// 削除画面を表示する
	@GetMapping("/staff/{staffId}/delete")
	public String showDelete(
			@PathVariable Integer staffId,
			Model model) {

		// ログイン中の認証情報を取得
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		// ログイン中のユーザー情報を取得
		LoginUser loginUser = (LoginUser) authentication.getPrincipal();

		// 院内システム管理者か確認
		if (!Integer.valueOf(2).equals(loginUser.getRoleId())) {
			throw new AccessDeniedException("削除する権限がありません。");
		}

		// 削除対象の職員情報を取得
		StaffDetailDto staff = staffService.getStaffDetail(staffId);

		// 職員情報を画面に渡す
		model.addAttribute("staff", staff);

		return "staff/staff-delete";
	}

	// 削除確認画面を表示する
	@GetMapping("/staff/{staffId}/delete/confirm")
	public String showDeleteConfirm(
			@PathVariable Integer staffId,
			Model model) {

		// ログイン中の認証情報を取得
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		// ログイン中のユーザー情報を取得
		LoginUser loginUser = (LoginUser) authentication.getPrincipal();

		// 院内システム管理者か確認
		if (!Integer.valueOf(2).equals(loginUser.getRoleId())) {
			throw new AccessDeniedException("削除する権限がありません。");
		}

		// 削除対象の職員情報を取得
		StaffDetailDto staff = staffService.getStaffDetail(staffId);

		// 職員情報を画面に渡す
		model.addAttribute("staff", staff);

		return "staff/staff-delete-confirm";
	}

	// 職員を削除する
	@PostMapping("/staff/{staffId}/delete/confirm")
	public String deleteStaff(@PathVariable Integer staffId) {

		// ログイン中の認証情報を取得
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		// 認証情報からログイン中のユーザー情報を取得
		LoginUser loginUser = (LoginUser) authentication.getPrincipal();

		// ログイン中の職員の権限IDを取得
		Integer loginRoleId = loginUser.getRoleId();

		// 院内システム管理者以外は削除できないようにする
		if (!Integer.valueOf(2).equals(loginRoleId)) {
			throw new AccessDeniedException("削除する権限がありません。");
		}

		// Serviceに削除処理を依頼する
		staffService.deleteStaff(staffId);

		// 職員一覧画面に戻る
		return "redirect:/staff/delete/complete";
	}

	// 削除完了画面を表示する
	@GetMapping("/staff/delete/complete")
	public String showDeleteComplete() {

		// 削除完了画面を表示する
		return "staff/staff-delete-complete";
	}
}
