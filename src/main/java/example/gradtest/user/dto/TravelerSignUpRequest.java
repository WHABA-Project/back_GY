package example.gradtest.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TravelerSignUpRequest {
    @NotBlank private String nickname;
    @NotBlank private String id;
    @NotBlank private String password;
    @Email @NotBlank private String email;
    private String travelStyle;
    private String guideStyle;
    private String koreanLevel;
}
