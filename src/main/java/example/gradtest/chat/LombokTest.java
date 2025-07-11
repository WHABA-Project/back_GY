package example.gradtest.chat;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LombokTest {
    private String name;
    private int age;

    public static void main(String[] args) {
        LombokTest user = LombokTest.builder()
                .name("테스트")
                .age(25)
                .build();

        System.out.println("이름: " + user.getName());
        System.out.println("나이: " + user.getAge());
    }
}
