package example.gradtest.matching.repository.jpa;

import example.gradtest.matching.Matching;
import example.gradtest.matching.MatchingState;
import example.gradtest.matching.repository.MatchingRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
@RequiredArgsConstructor
public class JpaMatchingRepository implements MatchingRepository {

    private final EntityManager em;

    @Override
    public Matching save(Matching matching) {
        em.persist(matching);
        return matching;
    }

    @Override
    public Matching findById(Long matchingId) {
        Matching matching = em.find(Matching.class, matchingId);

        if (matching == null) {
            return null;
        }
        return matching;
    }

    @Override
    public List<Matching> findByUserId(String userId) {
        String jpql = "select m from Matching m where m.user.userId = :userId";

        List<Matching> resultList = em.createQuery(jpql, Matching.class)
                .setParameter("userId", userId)
                .getResultList();

        return resultList;
    }

    @Override
    public List<Matching> findAll() {
        String jpql = "select m from Matching m";
        List<Matching> resultList = em.createQuery(jpql, Matching.class).getResultList();
        return resultList;
    }

    @Override
    public List<Matching> getSuccessMatching(String id) {
        String jpql = "select m form Matching m where m.state = :state and m.user.userId = :userId";
        List<Matching> resultList = em.createQuery(jpql, Matching.class)
                .setParameter("state", MatchingState.SUCCESS)
                .setParameter("userId", id)
                .getResultList();

        return resultList;
    }

    @Override
    public List<Matching> getWaitingMatching(String id) {
        String jpql = "select m form Matching m where m.state = :state and m.user.userId = :userId";
        List<Matching> resultList = em.createQuery(jpql, Matching.class)
                .setParameter("state", MatchingState.WAITING)
                .setParameter("userId", id)
                .getResultList();

        return resultList;
    }

    @Override
    public void deleteById(Long id) {
        Matching matching = em.find(Matching.class, id);

        if (matching != null) {
            em.remove(matching);
        }
    }

    @Override
    public Matching waitingToSuccess(Long id) {
        Matching matching = em.find(Matching.class, id);
        matching.setState(MatchingState.SUCCESS);
        return matching;
    }

    @Override
    public List<Matching> exceptSuccessMatching(String userId, Matching matching) {
        String jpql = "select m from Matching m where m.user.userId = :userId and m.travelDate = :travelDate and m.state = :state";
        List<Matching> resultList = em.createQuery(jpql, Matching.class)
                .setParameter("userId", userId)
                .setParameter("travelDate", matching.getTravelDate())
                .setParameter("state", MatchingState.WAITING)
                .getResultList();
        return resultList;
    }

    @Override
    public List<Matching> findByRequestUserId(String requestUserId) {
        String jpql = "select m from Matching m where m.requestUser.userId = :userId";
        List<Matching> resultList = em.createQuery(jpql, Matching.class)
                .setParameter("userId", requestUserId)
                .getResultList();
        return resultList;
    }
}