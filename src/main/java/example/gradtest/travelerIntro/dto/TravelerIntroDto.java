package example.gradtest.travelerIntro.dto;

import example.gradtest.user.userprofile.TravelerProfile;
import lombok.Getter;

@Getter
public class TravelerIntroDto {
    private String userid;      // 유저 ID
    private String nickname;    // 유저 이름 (엔티티 User.name)
    private String instagramId; // 인스타
    private int koreanLevel;    // 한국어 종합 레벨
    private String travelStyle; // 여행 스타일
    private String guideStyle;  // 선호 가이드 스타일

    public TravelerIntroDto(TravelerProfile profile) {
        this.userid = profile.getUser().getUserid();
        this.nickname = profile.getUser().getName();
        this.instagramId = profile.getInstagramId();
        this.koreanLevel = profile.getKoreanLevel();
        this.travelStyle = profile.getTravelStyle();
        this.guideStyle = profile.getGuideStyle();
    }
}