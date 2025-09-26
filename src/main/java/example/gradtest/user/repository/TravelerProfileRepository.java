package example.gradtest.user.repository;

import example.gradtest.user.userprofile.TravelerProfile;

import java.util.List;

public interface TravelerProfileRepository {

    TravelerProfile save(TravelerProfile travelerProfile);

    TravelerProfile findByUserId(String userId);

    List<TravelerProfile> findAll();
}
