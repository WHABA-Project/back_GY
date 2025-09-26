package example.gradtest.matching.controller;

import example.gradtest.matching.Matching;
import example.gradtest.matching.MatchingState;
import example.gradtest.matching.repository.MatchingRepository;
import example.gradtest.matching.service.MatchingService;
import example.gradtest.noticeboard.NoticeBoard;
import example.gradtest.noticeboard.repository.NoticeBoardRepository;
import example.gradtest.user.User;
import example.gradtest.user.repository.UserRepository;
import example.gradtest.user.userform.UserRole;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/matching") // ✅ 프론트는 이 경로로 호출
public class MatchingRestController {

    private final MatchingRepository matchingRepository;
    private final MatchingService matchingService;
    private final UserRepository userRepository;
    private final NoticeBoardRepository noticeBoardRepository;

    /** ✅ 매칭 신청 */
    @PostMapping("/{noticeBoardId}")
    public ResponseEntity<?> matching(@PathVariable long noticeBoardId, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }

        User requestUser = userRepository.findByUserId(userId);

        NoticeBoard findNotice = noticeBoardRepository.findById(noticeBoardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 신청글을 찾을 수 없습니다."));

        User receiveUser = findNotice.getUser();

        boolean okToMatch = matchingService.isOkToMatch(requestUser, receiveUser, findNotice);
        if (!okToMatch) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "매칭 불가"));
        }

        Matching matching = new Matching(receiveUser, requestUser, findNotice, MatchingState.WAITING, findNotice.getTravelDate());
        matchingRepository.save(matching);

        return ResponseEntity.ok(Map.of("ok", true, "matchingId", matching.getMatchingId()));
    }

    /** ✅ 여행자 요청 조회 */
    @GetMapping("/traveler")
    public ResponseEntity<?> travelerMatching(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }

        List<Matching> successMatching = matchingRepository.getSuccessMatching(userId);
        List<Matching> waitingMatching = matchingRepository.getWaitingMatching(userId);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "successMatching", successMatching,
                "waitingMatching", waitingMatching
        ));
    }

    /** ✅ 가이드 요청 조회 */
    @GetMapping("/guide")
    public ResponseEntity<?> guideMatching(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }

        List<Matching> successMatching = matchingRepository.getSuccessMatching(userId);
        List<Matching> waitingMatching = matchingRepository.getWaitingMatching(userId);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "successMatching", successMatching,
                "waitingMatching", waitingMatching
        ));
    }

    /** ✅ 매칭 수락 */
    @PostMapping("/success/{matchingId}")
    public ResponseEntity<?> successMatching(@PathVariable long matchingId, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }

        matchingService.successMatching(userId, matchingId);
        return ResponseEntity.ok(Map.of("ok", true, "message", "매칭 수락 완료"));
    }

    /** ✅ 매칭 거절/삭제 */
    @PostMapping("/delete/{matchingId}")
    public ResponseEntity<?> deleteMatching(@PathVariable long matchingId, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }

        matchingService.deleteMatching(matchingId);
        return ResponseEntity.ok(Map.of("ok", true, "message", "매칭 삭제 완료"));
    }

    /** ✅ 매칭 취소 */
    @PostMapping("/cancel/{matchingId}")
    public ResponseEntity<?> cancelMatching(@PathVariable long matchingId, HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }

        matchingService.deleteMatching(matchingId);
        return ResponseEntity.ok(Map.of("ok", true, "message", "매칭 취소 완료"));
    }
}