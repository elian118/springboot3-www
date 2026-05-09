package com.postelian.www.controller;

import com.postelian.www.domain.board.dto.BoardRequestDTO;
import com.postelian.www.domain.board.service.BoardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BoardController {
    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    // 글 작성 페이지
    @GetMapping("/board/create")
    public String createBoardPage() {
        return "createBoard";
    }

    // 글 작성 진행
    @PostMapping("/board/create")
    public String createBoard(BoardRequestDTO dto) {
        boardService.createOneBoard(dto);
        return "redirect:/board/read";
    }

    // 글 목록 페이지
    @GetMapping("/board/read")
    public String readBoardsPage(Model model) {
        model.addAttribute("BOARDLIST", boardService.readAllBoard());
        return "readBoards";
    }

    // 글 읽기 페이지
    @GetMapping("/board/read/{id}")
    public String readBoardPage(@PathVariable Long id, Model model) {
        model.addAttribute("BOARD", boardService.readOneBoard(id));
        return "readBoard";
    }

    // 글 수정 페이지
    @GetMapping("/board/update/{id}")
    public String updateBoardPage(@PathVariable Long id,  Model model) {
        if (!boardService.isAccess(id)) {
            return "redirect:/board/read";
        }

        model.addAttribute("BOARD", boardService.readOneBoard(id));
        return "updateBoard";
    }

    // 글 수정 진행
    @PostMapping("/board/update/{id}")
    public String updateBoard(@PathVariable Long id, BoardRequestDTO dto) {
        if (!boardService.isAccess(id)) {
            return "redirect:/board/read";
        }

        boardService.updateOneBoard(id, dto);
        return "redirect:/board/read/" + id;
    }

    // 글 삭제 진행
    @PostMapping("/board/delete/{id}")
    public String deleteBoard(@PathVariable Long id) {
        if (boardService.isAccess(id)) {
            boardService.deleteOneBoard(id);
        }

        return "redirect:/board/read";
    }

}
