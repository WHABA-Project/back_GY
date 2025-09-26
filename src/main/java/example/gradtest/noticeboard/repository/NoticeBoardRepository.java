package example.gradtest.noticeboard.repository;

import example.gradtest.noticeboard.NoticeBoard;
import example.gradtest.noticeboard.noticeboardform.EditNoticeBoardForm;

import java.util.List;
import java.util.Optional;

public interface NoticeBoardRepository {

    NoticeBoard save(NoticeBoard noticeBoard);

    Optional<NoticeBoard> findById(Long id);   // ✅ Optional 반환으로 수정

    List<NoticeBoard> findByUserId(String userId);

    void deleteById(Long id);

    NoticeBoard edit(Long noticeBoardId, EditNoticeBoardForm editNoticeBoardForm);

    List<NoticeBoard> findAll();

    List<NoticeBoard> arrayNoticeList(String region, String travelData, String finishTravelDate, String order);

    List<NoticeBoard> searchByKeyword(String searchWord);
}