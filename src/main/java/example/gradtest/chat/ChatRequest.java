package example.gradtest.chat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRequest {
    private String userId;
    private String message;

    public String getMessage() {
        return this.message;
    }

    public String getUserId() {
        return this.userId;
    }
}
