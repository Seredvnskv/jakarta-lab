package org.com.recipes.user.repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.com.recipes.core.exception.impl.InvalidArgumentException;
import org.com.recipes.core.exception.impl.NotFoundException;
import org.com.recipes.core.representation.repository.RepositoryInterface;
import org.com.recipes.user.entity.User;
import org.com.recipes.user.entity.id.UserId;

import java.util.Collection;
import java.util.Optional;

@ApplicationScoped
@NoArgsConstructor(access = AccessLevel.PROTECTED, force = true)
public class UserRepository implements RepositoryInterface<UserId, User> {

    private EntityManager em;

    @Inject
    public UserRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Collection<User> findAll() {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<User> query = builder.createQuery(User.class);
        Root<User> root = query.from(User.class);
        query.select(root);
        return em.createQuery(query).getResultList();
    }

    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    public Optional<User> findByUsername(String username) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<User> query = builder.createQuery(User.class);
        Root<User> root = query.from(User.class);
        query.select(root).where(builder.equal(root.get("username"), username));
        return Optional.ofNullable(em.createQuery(query).getSingleResult());
    }

    @Override
    @Transactional
    public User save(User user) {
        return em.merge(user);
    }

    @Override
    @Transactional
    public User update(User user) {
        return em.merge(user);
    }

    @Override
    @Transactional
    public void delete(UserId id) {
        User u = em.find(User.class, id);
        if (u != null) {
            em.remove(u);
        }
        else {
            throw new NotFoundException("User with id " + id + " not found");
        }
    }

    public byte[] findAvatar(UserId id) {
        User u = findById(id).orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
        if (u.getAvatar() == null) {
            throw new NotFoundException("User with id " + id + " has no avatar");
        }
        return u.getAvatar();
    }

    public byte[] updateAvatar(UserId id, byte[] avatar) {
        if (avatar == null || avatar.length == 0) {
            throw new InvalidArgumentException("Provided avatar is invalid");
        }
        User u = findById(id).orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
        u.setAvatar(avatar);
        return avatar;
    }

    public void deleteAvatar(UserId id) {
        User u = findById(id).orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
        u.setAvatar(null);
    }
}
