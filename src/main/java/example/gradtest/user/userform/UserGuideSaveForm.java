package example.gradtest.user.userform;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class UserGuideSaveForm {

    @NotBlank
    private String userid;

    @Email
    @NotBlank
    private String useremail;

    @NotBlank
    private String password;

    @NotBlank
    private String checkPassword;

    @NotBlank
    private String name;

    @NotBlank
    private String birth;

    @NotBlank
    private String nationality;

    @NotBlank
    private String gender;

    @NotBlank
    private String englishLevel;

    // ✅ 추가: 영어 증명서 파일
    private MultipartFile englishCertificate;
}