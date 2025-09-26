package example.gradtest.user.repository.jpa;

import example.gradtest.user.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import example.gradtest.user.repository.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
@RequiredArgsConstructor
public class JpaUserRepository implements UserRepository {

    private final EntityManager em;

    @Override
    public User save(User user) {
        em.persist(user);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        User user = em.find(User.class, id);
        return Optional.ofNullable(user);
    }

    @Override
    public User findByUseremail(String email) {
        return null;
    }

    @Override
    public User findByUserId(String userId) {
        return em.find(User.class, userId);
    }

    @Override
    public List<User> findAll() {
        String jpql = "select u from User u";
        return em.createQuery(jpql, User.class).getResultList();
    }

    @Override
    public String findUserId(String name, String email) {
        String jpql = "select u from User u WHERE u.name = :name AND u.useremail = :email";
        try {
            User findUser = em.createQuery(jpql, User.class)
                    .setParameter("name", name)
                    .setParameter("email", email)
                    .getSingleResult();
            return findUser.getUserid();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public String findUserIdByEmail(String email) {
        String jpql = "select u from User u WHERE u.useremail = :email";
        try {
            User findUser = em.createQuery(jpql, User.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return findUser.getUserid();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public void ChangePassword(User user, String password) {
        User findUser = em.find(User.class, user.getUserid());
        if (findUser != null) {
            findUser.setPassword(password);
        }
    }
}