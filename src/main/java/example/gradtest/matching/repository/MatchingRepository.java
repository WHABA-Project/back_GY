package example.gradtest.matching.repository;

import example.gradtest.matching.Matching;

import java.util.List;

public interface MatchingRepository {

    Matching save(Matching matching);

    Matching findById(Long matchingId);

    List<Matching> findByUserId(String userId);

    List<Matching> findAll();

    List<Matching> getSuccessMatching(String id);

    List<Matching> getWaitingMatching(String id);

    void deleteById(Long id);

    Matching waitingToSuccess(Long id);

    List<Matching> exceptSuccessMatching(String userId, Matching matching);

    List<Matching> findByRequestUserId(String requestUserId);
}