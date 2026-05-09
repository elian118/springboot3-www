package com.postelian.www.controller;

import com.postelian.www.domain.user.dto.UserRequestDTO;
import com.postelian.www.domain.user.dto.UserResponseDTO;
import com.postelian.www.domain.user.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 메인 페이지
    @GetMapping("/")
    public String mainPage() {
        return "main";
    }

    // 회원 가입 페이지
    @GetMapping("/user/join")
    public String joinPage() {
        return "join"; // join.mustache 파일 반환
    }

    // 회원 가입 진행
    @PostMapping("/user/join")
    public String joinProcess(UserRequestDTO dto) {
        userService.createOneUser(dto);
        return "redirect:/login";
    }


    // 회원 수정 페이지
    @GetMapping("/user/update/{username}")
    public String updatePage(@PathVariable String username, Model model) {
        // 본인 또는 ADMIN 권한만 접근 허용
        if (userService.isAccess(username)) {
            UserResponseDTO dto = userService.readOneUser(username);
            model.addAttribute("USER", dto); // 페이지에 USER 정보로 값을 넘겨 form에 표시할 수 있도록 함
            return "update";
        }

        return "redirect:/login";
    }

    // 회원 수정 진행
    @PostMapping("/user/update/{username}")
    public String updateProcess(@PathVariable String username, UserRequestDTO dto) {
        // 본인 또는 ADMIN 권한만 접근 허용
        if (userService.isAccess(username)) {
            userService.updateOneUser(dto, username);
        }

        return "redirect:/user/update/" + username;
    }

    // 회원 삭제 진행
    public String deleteUser(@PathVariable String username) {
        if (userService.isAccess(username)) {
            userService.deleteOneUser(username);
        }

        return "redirect:/";
    }

    // 로그인 페이지 (스프링 시큐리티가 기본 제공 -> 여기선 커스덤 로그인 페이지 안 씀)
    // 로그인 진행 (스프링 시큐리티가 기본 제공)
}
