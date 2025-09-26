package example.gradtest.user.repository;

import example.gradtest.user.User;


import java.util.List;
import java.util.Optional;

public interface UserRepository {

    public User save(User user);

    public User findByUserId(String userId);

    public List<User> findAll();

    public String findUserId(String name, String email);

    public String findUserIdByEmail(String email);

    public void ChangePassword(User user, String password);

    Optional<User> findById(Long userId);

    User findByUseremail(String email);


}


