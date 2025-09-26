package example.gradtest.user.repository;

import example.gradtest.user.userprofile.GuideProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuideProfileRepository extends JpaRepository<GuideProfile, Long> {

    // 표준: User 엔터티의 userid로 조회 (user.userid 컬럼 매핑)
    Optional<GuideProfile> findByUser_Userid(String userId);

    // 검증 여부로 조회
    List<GuideProfile> findByIsVerified(boolean isVerified);

    // 레거시 호환: 기존 컨트롤러에서 사용하던 시그니처 유지
    default GuideProfile findByUserId(String userId) {
        return findByUser_Userid(userId).orElse(null);
    }
}