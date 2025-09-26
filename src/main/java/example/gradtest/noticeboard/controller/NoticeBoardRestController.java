package example.gradtest.noticeboard.controller;

import example.gradtest.noticeboard.NoticeBoard;
import example.gradtest.noticeboard.noticeboardform.EditNoticeBoardForm;
import example.gradtest.noticeboard.repository.NoticeBoardRepository;
import example.gradtest.user.User;
import example.gradtest.user.repository.UserRepository;
import example.gradtest.user.repository.TravelerProfileRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notice-board")
@RequiredArgsConstructor
public class NoticeBoardRestController {

    private final NoticeBoardRepository noticeBoardRepository;
    private final UserRepository userRepository;
    private final TravelerProfileRepository travelerProfileRepository;

    /** 🔹 내 공고 목록 */
    @GetMapping("/my")
    public ResponseEntity<?> myNotices(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "message", "로그인 필요"));
        }
        return ResponseEntity.ok(
                Map.of("ok", true, "items", noticeBoardRepository.findByUserId(userId))
        );
    }

    /** 🔹 전체 공고 목록 */
    @GetMapping
    public Map<String, Object> list(@RequestParam(defaultValue = "전체") String region) {
        List<NoticeBoard> list;

        if ("전체".equals(region)) {
            // ✅ 전체일 때는 조건 없이 다 가져오기
            list = noticeBoardRepository.findAll();
        } else {
            // ✅ 특정 지역일 때만 필터 적용
            list = noticeBoardRepository.arrayNoticeList(region, null, null, "noticeBoardId desc");
        }

        return Map.of("ok", true, "items", list);
    }

    /** 🔹 상세 보기 */
    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        return noticeBoardRepository.findById(id)
                .map(board -> ResponseEntity.ok(Map.of("ok", true, "item", board)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("ok", false, "message", "신청글 없음")));
    }

    /** 🔹 글 작성 */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody NoticeBoard noticeBoard, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (userId == null || role == null || !"Traveler".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("ok", false, "message", "여행자 로그인 필요"));
        }

        User user = Optional.ofNullable(userRepository.findByUserId(userId))
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        noticeBoard.setUser(user);

        NoticeBoard saved = noticeBoardRepository.save(noticeBoard);
        return ResponseEntity.ok(Map.of("ok", true, "id", saved.getNoticeBoardId()));
    }

    /** 🔹 글 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<?> edit(@PathVariable Long id,
                                  @RequestBody EditNoticeBoardForm form,
                                  HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        return noticeBoardRepository.findById(id)
                .map(board -> {
                    if (!board.getUser().getUserid().equals(userId)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(Map.of("ok", false, "message", "권한 없음"));
                    }
                    noticeBoardRepository.edit(id, form);
                    return ResponseEntity.ok(Map.of("ok", true));
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("ok", false, "message", "글 없음")));
    }

    /** 🔹 글 삭제 */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        return noticeBoardRepository.findById(id)
                .map(board -> {
                    if (!board.getUser().getUserid().equals(userId)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(Map.of("ok", false, "message", "권한 없음"));
                    }
                    noticeBoardRepository.deleteById(id);
                    return ResponseEntity.ok(Map.of("ok", true));
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("ok", false, "message", "글 없음")));
    }
}