package example.gradtest.admin;

import example.gradtest.user.repository.GuideProfileRepository;
import example.gradtest.user.userprofile.GuideProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")

public class AdminController {

    private final GuideProfileRepository guideProfileRepository;

    @GetMapping("/pending-guides")
    public String showPendingGuides(Model model) {
        List<GuideProfile> pendingList = guideProfileRepository.findByIsVerified(false);
        model.addAttribute("pendingGuides", pendingList);
        return "admin/pending-guides";
    }

    @PostMapping("/approve/{id}")
    public String approveGuide(@PathVariable Long id) {
        GuideProfile guide = guideProfileRepository.findById(id).orElseThrow();
        guide.setVerified(true);
        guideProfileRepository.save(guide);
        return "redirect:/admin/pending-guides";
    }
}
