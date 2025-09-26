package example.gradtest.matching.service;

import example.gradtest.matching.Matching;
import example.gradtest.matching.repository.MatchingRepository;
import example.gradtest.noticeboard.NoticeBoard;
import example.gradtest.user.User;
import example.gradtest.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final MatchingRepository matchingRepository;
    private final UserRepository userRepository;

    public void deleteMatching(long matchingId) {
        matchingRepository.deleteById(matchingId);
    }

    public void successMatching(String userId, long matchingId) {
        Matching findMatching = matchingRepository.waitingToSuccess(matchingId); // 성사된 매칭을 성공으로 변환

        List<Matching> exceptSuccessMatching = matchingRepository.exceptSuccessMatching(userId, findMatching); // 같은 날짜에 있는 성공 매칭을 제외한 나머지 매칭 찾음

        // 찾은 매칭들을 모두 삭제함
        for (Matching matching : exceptSuccessMatching) {
            matchingRepository.deleteById(matching.getMatchingId());
        }
    }

    public boolean isOkToMatch(User requestUser, User receiveUser, NoticeBoard noticeBoard) {
        // 같은 직업끼리는 신청 불가
        if (requestUser.getUserRole() == receiveUser.getUserRole()) {
            return false;
        }

        // 같은 날짜에는 신청 불가
        List<Matching> matchingByRequest = matchingRepository.findByRequestUserId(requestUser.getUserid());
        for (Matching matching : matchingByRequest) {
            if (noticeBoard.getTravelDate().equals(matching.getTravelDate())) {
                return false;
            }
        }

        // 같은 게시글에 중복 신청 금지
        for (Matching matching : matchingByRequest) {
            if (matching.getNoticeBoard().getNoticeBoardId() == noticeBoard.getNoticeBoardId()) {
                return false;
            }
        }

        return true;
    }
}