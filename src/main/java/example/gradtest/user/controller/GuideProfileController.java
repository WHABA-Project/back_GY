package example.gradtest.user.controller;

import example.gradtest.user.repository.GuideProfileRepository;
import example.gradtest.user.userprofile.GuideProfile;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/guide")
public class GuideProfileController {

    private final GuideProfileRepository guideProfileRepository;

    private final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    @PostMapping("/upload-id")
    public ResponseEntity<String> uploadIdImage(@RequestParam("userId") String userId,
                                                @RequestParam("file") MultipartFile file) throws IOException {
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        String path = UPLOAD_DIR + fileName;
        file.transferTo(new File(path));

        GuideProfile profile = guideProfileRepository.findByUserId(userId);
        profile.setIdImagePath("/uploads/" + fileName); // 웹에서 접근 가능하도록 상대경로로 저장
        profile.setVerified(false);
        guideProfileRepository.save(profile);

        return ResponseEntity.ok("신분증 업로드 완료. 관리자 승인을 기다려주세요.");
    }
}
