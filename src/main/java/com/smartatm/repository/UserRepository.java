package com.smartatm.repository;

import com.smartatm.entity.User;
import com.smartatm.enums.Role;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for User persistence and authentication lookups.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(Role role);

    long countByRoleIn(Collection<Role> roles);

    long countByRoleAndActiveTrue(Role role);

    List<User> findAllByOrderByCreatedAtDescUserIdDesc();
}

