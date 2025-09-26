package example.gradtest.guideIntro.service;

import example.gradtest.user.repository.GuideProfileRepository;
import example.gradtest.user.userprofile.GuideProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuideIntroService {

    private final GuideProfileRepository guideProfileRepository;

    /**
     * 모든 가이드 조회
     */
    public List<GuideProfile> findAllGuides() {
        return guideProfileRepository.findAll();
    }

    /**
     * 가이드 저장
     */
    public GuideProfile saveGuide(GuideProfile guideProfile) {
        return guideProfileRepository.save(guideProfile);
    }

    /**
     * 특정 유저ID로 가이드 조회
     */
    public GuideProfile findByUserId(String userId) {
        return guideProfileRepository.findByUserId(userId);
    }

    /**
     * 인증 여부로 가이드 조회
     */
    public List<GuideProfile> findByIsVerified(boolean isVerified) {
        return guideProfileRepository.findByIsVerified(isVerified);
    }
}