package com.assethub.repository;

import com.assethub.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    @Query("select u from User u where u.username = :username and (u.deleted is null or u.deleted = false)")
    Optional<User> findActiveByUsername(@Param("username") String username);

    @Query("select u from User u where u.id = :id and (u.deleted is null or u.deleted = false)")
    Optional<User> findActiveById(@Param("id") Long id);

    @Query("select u from User u where u.deleted is null or u.deleted = false")
    List<User> findActiveUsers();

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
