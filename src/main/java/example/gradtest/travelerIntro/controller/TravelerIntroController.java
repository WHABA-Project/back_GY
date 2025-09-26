package example.gradtest.travelerIntro.controller;

import example.gradtest.travelerIntro.service.TravelerIntroService;
import example.gradtest.user.userprofile.TravelerProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class TravelerIntroController {

    private final TravelerIntroService travelerIntroService;

    // ✅ 서버사이드 렌더링 (타임리프 뷰)
    @GetMapping("/traveler-introduce")
    public String travelerIntroduce(Model model) {
        List<TravelerProfile> allTravelers = travelerIntroService.findAllTravelers();
        model.addAttribute("travelerList", allTravelers);
        return "traveler/travelerList";
    }

    // ✅ React 프론트엔드용 API
    @GetMapping("/api/travelers")
    @ResponseBody
    public List<TravelerProfile> getAllTravelers() {
        return travelerIntroService.findAllTravelers();
    }
}