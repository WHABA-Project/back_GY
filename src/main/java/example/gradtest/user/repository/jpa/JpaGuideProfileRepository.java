package example.gradtest.user.repository.jpa;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import example.gradtest.user.userprofile.GuideProfile;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;

@Repository
@Transactional
@RequiredArgsConstructor
public class JpaGuideProfileRepository {

    private final EntityManager em;

    /** 직접 persist가 필요할 때만 사용 (대부분은 Spring Data JPA save 사용 권장) */
    public GuideProfile save(GuideProfile guideProfile) {
        em.persist(guideProfile);
        return guideProfile;
    }

    /** userid로 프로필 조회 (PK가 아니라서 JPQL 사용) */
    public GuideProfile findByUserId(String userId) {
        return em.createQuery(
                "select g from GuideProfile g where g.user.userid = :userId",
                GuideProfile.class
        )
        .setParameter("userId", userId)
        .getResultStream()
        .findFirst()
        .orElse(null);
    }

    public void changeLanguageLevel(String userId, String languageLevel) {
        GuideProfile profile = findByUserId(userId);
        if (profile != null) {
            profile.setLanguageLevel(languageLevel);
            em.merge(profile);
        }
    }

    public void changeAddress(String userId, String address) {
        GuideProfile profile = findByUserId(userId);
        if (profile != null) {
            profile.setAddress(address);
            em.merge(profile);
        }
    }

    public void changeInstagramId(String userId, String instagramId) {
        GuideProfile profile = findByUserId(userId);
        if (profile != null) {
            profile.setInstagramId(instagramId);
            em.merge(profile);
        }
    }

    public void setStar(String userId, int star) {
        GuideProfile profile = findByUserId(userId);
        if (profile != null) {
            profile.setStar(star);
            em.merge(profile);
        }
    }

    public void changeVerified(String userId, boolean isVerified) {
        GuideProfile profile = findByUserId(userId);
        if (profile != null) {
            profile.setVerified(isVerified);
            em.merge(profile);
        }
    }

    public List<GuideProfile> findAll() {
        return em.createQuery("select g from GuideProfile g", GuideProfile.class)
                 .getResultList();
    }

    public Optional<GuideProfile> findById(Long id) {
        return Optional.ofNullable(em.find(GuideProfile.class, id));
    }
}