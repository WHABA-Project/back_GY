package example.gradtest.user.repository;

import example.gradtest.user.userprofile.GuideProfile;

import java.util.List;
import java.util.Optional;



public interface GuideProfileRepository {

    GuideProfile save(GuideProfile guideProfile);

    void changeLanguageLevel(String userId, String languageLevel);

    void changeAddress(String userId, String address);

    void changeInstagramId(String userId, String instagramId);

    void setStar(String userId, int star);

    GuideProfile findByUserId(String userId);

    List<GuideProfile> findAll();

    // ✅ 신분증 이미지 경로 저장
    void changeIdImagePath(String userId, String path);

    // ✅ 관리자 승인 여부 변경
    void changeVerified(String userId, boolean isVerified);

    // ✅ 미승인 가이드 전체 조회
    List<GuideProfile> findByIsVerified(boolean isVerified);

    Optional<GuideProfile> findById(Long id);

}
