package com.postelian.www.domain.user.dto;

import com.postelian.www.domain.user.entity.UserEntity;
import lombok.*;

@Getter
@Setter
@Builder // 빌더 패턴 적용
@AllArgsConstructor // 빌더를 쓰기 위해 모든 필드 생성자 필요
@NoArgsConstructor  // 기본 생성자 - JSON 파싱 편의
public class UserResponseDTO {
    private String username;
    private String nickname;
    private String role;

    public UserResponseDTO(UserEntity user) {
        this.username = user.getUsername();
        this.nickname = user.getNickname();
        this.role = user.getRole().toString();
    }
}
