package com.postelian.www.domain.user.service;

import com.postelian.www.domain.user.dto.UserRequestDTO;
import com.postelian.www.domain.user.dto.UserResponseDTO;
import com.postelian.www.domain.user.entity.UserEntity;
import com.postelian.www.domain.user.entity.UserRoleType;
import com.postelian.www.domain.user.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // Controller 단에서 호출해서 사용할 수 있도록 public 선언
    public Boolean isAccess(String username) {
        // 현재 로그인 돼 있는 사용자명
        String sessionUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        // 현재 로그인 돼 있는 사용자의 role
        String sessionRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().iterator().next().getAuthority();

        // 수직적으로 ADMIN이면 무조건 접근 가능
        if ("ROLE_ADMIN".equals(sessionRole)) {
            return true;
        }

        // 수평적으로 특정 행위를 수행할 사용자에 대해 로그인된 사용자와 동일인물인지 -> 그 외 접근 불가
        return username.equals(sessionUsername);
    }

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 사용자 등록
    @Transactional // 요청 처리 실패 시 DB를 요청 처리 전 상태로 복구시켜주는 처리
    public void createOneUser(UserRequestDTO dto) {
        String username = dto.getUsername();
        String password = dto.getPassword();
        String nickname = dto.getNickname();

        // 동일 username 존재 여부 확인
        if (userRepository.existsByUsername(username)) {
            return;
        }

        // 사용자에 대한 Entity 생성: DTO -> Entity 및 추가 정보 Set
        UserEntity entity = new UserEntity();
        entity.setUsername(username);
        entity.setPassword(passwordEncoder.encode(password));
        entity.setNickname(nickname);
        entity.setRole(UserRoleType.USER);

        // Entity 저장
        userRepository.save(entity);
    }

    // 사용자 한 명 상세 조회
    @Transactional(readOnly = true)
    public UserResponseDTO readOneUser(String username) {
        UserEntity entity = userRepository.getOrThrow(username);

        return new UserResponseDTO(entity);
    }

    // 전체 사용자 조회
    @Transactional(readOnly = true)
    public List<UserResponseDTO> readAllUsers() {
        /*
        List<UserEntity> list = userRepository.findAll();
        List<UserResponseDTO> dtos = new ArrayList<>();

        for (UserEntity user : list) {
            UserResponseDTO dto = new UserResponseDTO();
            dto.setUsername(user.getUsername());
            dto.setNickname(user.getNickname());
            dto.setRole(user.getRole().toString());
            dtos.add(dto);
        }

        return dtos;
        */

        return userRepository.findAll().stream()
                .map(UserResponseDTO::new)
                .collect(Collectors.toList());
    }

    // 사용자 로그인 (읽기지만, 시큐리티 형식으로 맞춰야 함 -> UserDetailsService 인터페이스 구현)
    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity entity = userRepository.getOrThrow(username);

        return User.builder()
                .username(entity.getUsername())
                .password(entity.getPassword())
                .roles(entity.getRole().toString())
                .build();
    }

    // 사용자 정보 수정
    @Transactional
    public void updateOneUser(UserRequestDTO dto, String username) {
        UserEntity entity = userRepository.getOrThrow(username);;

        // dto에 누락정보가 있다면 기존 정보로 채워 넣기
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getNickname() != null && !dto.getNickname().isEmpty()) {
            entity.setNickname(dto.getNickname());
        }

        userRepository.save(entity);
    }

    // 사용자 한 명 삭제
    @Transactional
    public void deleteOneUser(String username) {
        userRepository.getOrThrow(username);;
        userRepository.deleteByUsername(username);
    }
}
