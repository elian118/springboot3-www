package com.postelian.www.domain.board.service;

import com.postelian.www.domain.board.dto.BoardRequestDTO;
import com.postelian.www.domain.board.dto.BoardResponseDTO;
import com.postelian.www.domain.board.entity.BoardEntity;
import com.postelian.www.domain.board.repository.BoardRepository;
import com.postelian.www.domain.user.entity.UserEntity;
import com.postelian.www.domain.user.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BoardService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    public BoardService(BoardRepository boardRepository, UserRepository userRepository) {
        this.boardRepository = boardRepository;
        this.userRepository = userRepository;
    }

    // 게시글 접근 권한 확인
    // Controller 단에서 호출해서 사용할 수 있도록 public 선언
    public Boolean isAccess(Long id) {
        // 현재 로그인 돼 있는 사용자명
        String sessionUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        // 현재 로그인 돼 있는 사용자의 role
        String sessionRole = SecurityContextHolder.getContext().getAuthentication().getAuthorities().iterator().next().getAuthority();

        // 수직적으로 ADMIN이면 무조건 접근 가능
        if ("ROLE_ADMIN".equals(sessionRole)) {
            return true;
        }

        // 특정 게시글에 대해 사용자가 작성했는지 확인 -> 그 외 접근 불가
        String boardUsername = boardRepository.getOrThrow(id).getUserEntity().getUsername();
        return sessionUsername.equals(boardUsername);
    }

    // 글 등록
    @Transactional
    public void createOneBoard(BoardRequestDTO dto) {
        BoardEntity boardEntity = new BoardEntity();
        boardEntity.setTitle(dto.getTitle());
        boardEntity.setContent(dto.getContent());
        // 게시글 저장
        boardRepository.save(boardEntity);

        // 현재 게시글을 작성하는 사용자 정보 가져오기
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity userEntity = userRepository.getOrThrow(username);

        // 연관 관계를 만드는 메서드 호출
        userEntity.addBoardEntity(boardEntity);
        userRepository.save(userEntity);
    }

    // 글 상세조회
    @Transactional(readOnly = true)
    public BoardResponseDTO readOneBoard(Long id) {
        BoardEntity boardEntity = boardRepository.getOrThrow(id);
        return new BoardResponseDTO(boardEntity);

        /* 또는 Builder 메서드 사용
        return BoardResponseDTO.builder()
                .id(boardEntity.getId())
                .title(boardEntity.getTitle())
                .content(boardEntity.getContent())
                .build();
        */
    }

    // 전체 글 조회 -> 나중에 Pageable로 페이징 처리
    @Transactional(readOnly = true)
    public List<BoardResponseDTO> readAllBoard() {
        return boardRepository.findAll().stream()
                .map(BoardResponseDTO::new)
                .collect(Collectors.toList());
    }

    // 글 수정
    @Transactional
    public void updateOneBoard(Long id, BoardRequestDTO dto) {
        BoardEntity boardEntity = boardRepository.getOrThrow(id);

        boardEntity.setTitle(dto.getTitle());
        boardEntity.setContent(dto.getContent());

        boardRepository.save(boardEntity);
    }

    // 글 삭제
    @Transactional
    public void deleteOneBoard(Long id) {
        BoardEntity boardEntity = boardRepository.getOrThrow(id);
        boardRepository.deleteById(boardEntity.getId());
    }
}
