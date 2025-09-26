package example.gradtest.user.controller;

import example.gradtest.user.User;
import example.gradtest.user.service.UserService;
import example.gradtest.user.userform.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import example.gradtest.user.repository.GuideProfileRepository;
import example.gradtest.user.repository.TravelerProfileRepository;
import example.gradtest.user.repository.UserRepository;
import example.gradtest.user.userprofile.GuideProfile;
import example.gradtest.user.userprofile.TravelerProfile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

// ✅ JSON 응답에 필요한 import
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final GuideProfileRepository guideProfileRepository;
    private final TravelerProfileRepository travelerProfileRepository;

    @GetMapping("/choose-role")
    public String chooseRole() {
        return "user/choose-role";
    }

    @GetMapping("/save-traveler")
    public String saveTraveler() {
        return "user/join";
    }

    // ✅ Traveler 저장 (폼 방식)
    @PostMapping(value = "/save-traveler", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String saveUserTraveler(
            @Validated @ModelAttribute UserTravelerSaveForm userTravelerSaveForm,
            BindingResult bindingResult) {

        boolean isOkPassword = userService.checkPassword(userTravelerSaveForm.getPassword());
        boolean isSamePassword = userService.isSamePassword(
                userTravelerSaveForm.getPassword(), userTravelerSaveForm.getCheckPassword());

        if (!isOkPassword) {
            bindingResult.rejectValue("password", "checkPasswordForm");
        }
        if (!isSamePassword) {
            bindingResult.rejectValue("password", "isSamePassword");
        }

        if (bindingResult.hasErrors()) {
            return "user/join";
        }

        User saveUser = new User(
                userTravelerSaveForm.getUserid(),
                userTravelerSaveForm.getUseremail(),
                userTravelerSaveForm.getPassword(),
                userTravelerSaveForm.getName(),
                userTravelerSaveForm.getBirth(),
                userTravelerSaveForm.getNationality(),
                userTravelerSaveForm.getGender(),
                UserRole.Traveler
        );
        saveUser.setCreateDate(LocalDateTime.now());
        userRepository.save(saveUser);

        return "redirect:/user/login";
    }

    // ✅ Traveler 저장 (JSON)
    @PostMapping(value = "/save-traveler", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> saveUserTravelerJson(@RequestBody Map<String, Object> body) {

        String userid        = asText(body.get("userid"));
        String useremail     = firstNonEmpty(asText(body.get("useremail")), asText(body.get("email")));
        String password      = asText(body.get("password"));
        String checkPassword = firstNonEmpty(asText(body.get("checkPassword")), asText(body.get("confirmPassword")));
        String name          = asText(body.get("name"));
        String birth         = asText(body.get("birth"));
        String nationality   = asText(body.get("nationality"));
        String gender        = asText(body.get("gender"));

        if (isBlank(userid) || isBlank(useremail) || isBlank(password) || isBlank(checkPassword)) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "필수 항목 누락"));
        }

        boolean isOkPassword = userService.checkPassword(password);
        boolean isSamePassword = userService.isSamePassword(password, checkPassword);

        if (!isOkPassword) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "비밀번호 규칙 위반"));
        }
        if (!isSamePassword) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "비밀번호가 일치하지 않습니다."));
        }

        try {
            User saveUser = new User(userid, useremail, password, name, birth, nationality, gender, UserRole.Traveler);
            saveUser.setCreateDate(LocalDateTime.now());
            userRepository.save(saveUser);

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "userId", saveUser.getUserid(),
                    "message", "회원가입 완료. 로그인해주세요."
            ));
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "아이디/이메일 중복 또는 누락"));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("ok", false, "message", "서버 오류"));
        }
    }

    // ✅ Traveler 2단계 (JSON)
    @PostMapping(value = "/save-traveler-2", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> saveTravelerStyleJson(@RequestBody Map<String, Object> body) {
        try {
            String userId = String.valueOf(body.get("userId"));
            User user = userRepository.findByUserId(userId);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("ok", false, "message", "해당 유저 없음"));
            }

            TravelerProfile profile = new TravelerProfile(
                    (String) body.get("travelStyle"),
                    (String) body.get("GuideStyle"),
                    (Integer) body.get("koreanSpeckLevel"),
                    (Integer) body.get("koreanListenLevel"),
                    (Integer) body.get("koreanWriteLevel")
            );
            profile.setUser(user);

            int koreanLevel = userService.koreanLevel(
                    profile.getKoreanSpeckLevel(),
                    profile.getKoreanWriteLevel(),
                    profile.getKoreanListenLevel()
            );
            profile.setKoreanLevel(koreanLevel);

            travelerProfileRepository.save(profile);

            return ResponseEntity.ok(Map.of("ok", true));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("ok", false, "message", "서버 오류"));
        }
    }

    // ✅ Guide 저장 (multipart/form-data)
    @PostMapping(value = "/save-guide", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseBody
    public ResponseEntity<?> saveUserGuideJson(
            @Validated @ModelAttribute UserGuideSaveForm userGuideSaveForm,
            BindingResult bindingResult) {

        boolean isOkPassword = userService.checkPassword(userGuideSaveForm.getPassword());
        boolean isSamePassword = userService.isSamePassword(
                userGuideSaveForm.getPassword(),
                userGuideSaveForm.getCheckPassword()
        );

        if (!isOkPassword || !isSamePassword) {
            return ResponseEntity.badRequest().body(Map.of("ok", false, "message", "비밀번호 검증 실패"));
        }

        try {
            User saveUser = new User(
                    userGuideSaveForm.getUserid(),
                    userGuideSaveForm.getUseremail(),
                    userGuideSaveForm.getPassword(),
                    userGuideSaveForm.getName(),
                    userGuideSaveForm.getBirth(),
                    userGuideSaveForm.getNationality(),
                    userGuideSaveForm.getGender(),
                    UserRole.Guide
            );
            saveUser.setCreateDate(LocalDateTime.now());
            userRepository.save(saveUser);

            GuideProfile guideProfile = new GuideProfile(userGuideSaveForm.getEnglishLevel());
            guideProfile.setUser(saveUser);

            if (userGuideSaveForm.getEnglishCertificate() != null
                    && !userGuideSaveForm.getEnglishCertificate().isEmpty()) {
                String fileName = saveUser.getUserid() + "_" +
                        userGuideSaveForm.getEnglishCertificate().getOriginalFilename();
                guideProfile.setIdImagePath(fileName);
            }

            guideProfileRepository.save(guideProfile);

            return ResponseEntity.ok(Map.of("ok", true, "message", "가이드 회원가입 완료. 로그인해주세요."));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("ok", false, "message", "서버 오류"));
        }
    }

    // ✅ 로그인
    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<?> loginJson(@Validated @ModelAttribute("user") UserLoginForm userLoginForm,
                                       BindingResult bindingResult,
                                       HttpServletRequest request) {

        User loginUser = userService.loginCheck(userLoginForm.getUserid(), userLoginForm.getPassword());
        if (loginUser == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "아이디/비밀번호 오류"));
        }

        loginUser.setLoginTime(LocalDateTime.now());
        HttpSession session = request.getSession();
        session.setAttribute("userId", loginUser.getUserid());
        session.setAttribute("user", loginUser);
        session.setAttribute("role", loginUser.getUserRole().name());



        return ResponseEntity.ok(Map.of("ok", true));
    }



    // ✅ 세션 확인
    @GetMapping("/api/session/me")
    @ResponseBody
    public ResponseEntity<?> me(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("ok", false, "message", "로그인 필요"));
        }
        return ResponseEntity.ok(Map.of(
                "ok", true,
                "userid", user.getUserid(),
                "name", user.getName(),
                "role", user.getUserRole().name(),
                "email", user.getUseremail(),
                "gender", user.getGender(),
                "nationality", user.getNationality()
        ));
    }

    // ✅ 로그아웃
    @PostMapping("/api/session/logout")
    @ResponseBody
    public ResponseEntity<?> logout(HttpSession session) {
        try { session.invalidate(); } catch (Exception ignore) {}
        return ResponseEntity.ok(Map.of("ok", true));
    }

    // ⬇️ 유틸
    private static String asText(Object v) {
        return v == null ? null : String.valueOf(v).trim();
    }
    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
    private static String firstNonEmpty(String... vals) {
        if (vals == null) return null;
        for (String v : vals) if (!isBlank(v)) return v;
        return null;
    }

    @PostMapping(value = "/login/id-find-json", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseBody
    public ResponseEntity<?> findUserIdByEmail(@RequestParam("useremail") String useremail) {
        try {
            String userid = userRepository.findUserIdByEmail(useremail);

            if (userid == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "ok", false,
                        "message", "해당 이메일로 가입된 아이디가 없습니다."
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "userid", userid,
                    "message", "아이디 찾기 성공"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "ok", false,
                    "message", "서버 오류"
            ));
        }
    }



    // ✅ 비밀번호 변경
    @PostMapping(value = "/login/change-password", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @ResponseBody
    public ResponseEntity<?> changePassword(
            @RequestParam("userid") String userid,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "ok", false,
                        "message", "비밀번호가 일치하지 않습니다."
                ));
            }

            User user = userRepository.findByUserId(userid);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of(
                        "ok", false,
                        "message", "해당 아이디가 존재하지 않습니다."
                ));
            }

            userRepository.ChangePassword(user, newPassword);

            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "message", "비밀번호가 성공적으로 변경되었습니다."
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "ok", false,
                    "message", "서버 오류"
            ));
        }
    }
}