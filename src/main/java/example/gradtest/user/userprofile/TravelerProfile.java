package example.gradtest.user.userprofile;

import example.gradtest.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "traveler_profile")
@Getter
@Setter
public class TravelerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "userid")  // ✅ FK 컬럼명 일치
    private User user;

    @Column
    private String travelStyle;

    @Column
    private String guideStyle;   // ✅ 소문자 guideStyle (React와 맞춤)

    @Column
    private String instagramId;

    @Column
    private int koreanSpeckLevel;  // ✅ 프론트 그대로 Speck 유지

    @Column
    private int koreanListenLevel;

    @Column
    private int koreanWriteLevel;

    @Column
    private int koreanLevel;   // ✅ 소문자로 변경

    public TravelerProfile() {} // JPA 기본 생성자

    public TravelerProfile(String travelStyle, String guideStyle, int koreanSpeckLevel, int koreanListenLevel, int koreanWriteLevel) {
        this.travelStyle = travelStyle;
        this.guideStyle = guideStyle;
        this.instagramId = "인스타그램 아이디를 작성해주세요";
        this.koreanSpeckLevel = koreanSpeckLevel;
        this.koreanListenLevel = koreanListenLevel;
        this.koreanWriteLevel = koreanWriteLevel;
    }
}