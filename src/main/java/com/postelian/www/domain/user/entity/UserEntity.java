package com.postelian.www.domain.user.entity;

import com.postelian.www.domain.board.entity.BoardEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String nickname;

    @Enumerated(EnumType.STRING) // 이렇게 선언해야 DB에 0, 1 대신 "ADMIN", "USER"로 저장됨
    private UserRoleType role;

    // 외래키 연관관계 매핑(1:N) - Nullable
    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BoardEntity> boardEntityList = new ArrayList<>();

    // 글 등록
    public void addBoardEntity(BoardEntity entity) {
        entity.setUserEntity(this);
        boardEntityList.add(entity);
    }

    // 글 삭제
    public void removeBoardEntity(BoardEntity entity) {
        entity.setUserEntity(null); // 이 조치를 안하면 DB에선 삭제되도, ORM은 여전히 기존 글 정보를 가지고 있는 불일치 상태가 발생
        boardEntityList.remove(entity);
    }
}
