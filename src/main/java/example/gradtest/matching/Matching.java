package example.gradtest.matching;

import example.gradtest.noticeboard.NoticeBoard;
import example.gradtest.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "matching")
@Getter
@Setter
public class Matching {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long matchingId;

    // ✅ FK: userTraveler.userid
    @ManyToOne
    @JoinColumn(name = "receiver_id", referencedColumnName = "userid")
    private User user; // 신청 받은 유저 (게시글 주인)

    // ✅ FK: userTraveler.userid
    @ManyToOne
    @JoinColumn(name = "requester_id", referencedColumnName = "userid")
    private User requestUser; // 신청하는 유저

    @OneToOne
    @JoinColumn(name = "notice_board_id", referencedColumnName = "notice_board_id")
    private NoticeBoard noticeBoard;

    @Column
    @Enumerated(EnumType.STRING)
    private MatchingState state; // 대기 또는 승인

    @Column
    private String travelDate;

    public Matching(User user, User requestUser, NoticeBoard noticeBoard, MatchingState state, String travelDate) {
        this.user = user;
        this.requestUser = requestUser;
        this.noticeBoard = noticeBoard;
        this.state = state;
        this.travelDate = travelDate;
    }

    public Matching() {} // ✅ JPA 기본 생성자
}