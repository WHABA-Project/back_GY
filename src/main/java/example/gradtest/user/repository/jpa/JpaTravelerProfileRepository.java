package example.gradtest.user.repository.jpa;

import example.gradtest.user.repository.TravelerProfileRepository;
import example.gradtest.user.userprofile.TravelerProfile;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
@RequiredArgsConstructor
public class JpaTravelerProfileRepository implements TravelerProfileRepository {

    private final EntityManager em;

    @Override
    public TravelerProfile save(TravelerProfile travelerProfile) {
        if (travelerProfile.getId() == null) {
            em.persist(travelerProfile);
            return travelerProfile;
        } else {
            return em.merge(travelerProfile);
        }
    }

    @Override
    public TravelerProfile findByUserId(String userId) {
        try {
            return em.createQuery(
                            "select t from TravelerProfile t where t.user.userid = :userId",
                            TravelerProfile.class
                    )
                    .setParameter("userId", userId)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public List<TravelerProfile> findAll() {
        return em.createQuery("select t from TravelerProfile t", TravelerProfile.class)
                .getResultList();
    }
}