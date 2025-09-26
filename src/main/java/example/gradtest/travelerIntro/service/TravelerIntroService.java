package example.gradtest.travelerIntro.service;

import example.gradtest.user.repository.TravelerProfileRepository;
import example.gradtest.user.userprofile.TravelerProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TravelerIntroService {

    private final TravelerProfileRepository travelerProfileRepository;

    /**
     * 모든 여행자 조회
     */
    public List<TravelerProfile> findAllTravelers() {
        return travelerProfileRepository.findAll();
    }

    /**
     * 특정 유저ID로 여행자 조회
     */
    public TravelerProfile findByUserId(String userId) {
        return travelerProfileRepository.findByUserId(userId);
    }
}