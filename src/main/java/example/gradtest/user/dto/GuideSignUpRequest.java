package example.gradtest.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GuideSignUpRequest {
    @NotBlank private String nickname;
    @NotBlank private String id;
    @NotBlank private String password;
    @Email @NotBlank private String email;
    @NotNull private Integer birthYear; // 프론트 구조에 맞게 필드 구성
    private String country;
    private String gender;
    // GuideProfile 관련 필드
    private String instagramId;
    private String address;
    private String languageLevel;
}
