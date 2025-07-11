package example.gradtest.chat;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
public class ChatBotController {

    private final ChatLogRepository chatLogRepository;
    private final FaqRepository faqRepository;



    @PostMapping
    public ResponseEntity<String> handleChat(@RequestBody ChatRequest request) {
        String input = request.getMessage();
        String response = generateBotResponse(input);

        ChatLog log = new ChatLog();
        log.setUserId(request.getUserId());
        log.setMessage(input);
        log.setResponse(response);

        chatLogRepository.save(log);
        return ResponseEntity.ok(response);
    }

    private String generateBotResponse(String message) {
        List<Faq> faqs = faqRepository.findAll();
        for (Faq faq : faqs) {
            if (message.contains(faq.getQuestion())) {
                return faq.getAnswer();
            }
        }

        if (message.contains("관리자") || message.contains("연결")) {
            return "관리자에게 연결을 요청하였습니다. 빠르게 답변드릴게요!";
        }

        return "죄송합니다. 정확한 내용을 이해하지 못했어요. 다시 말씀해주시겠어요?";
    }
}
