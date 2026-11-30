package ru.circus.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.circus.model.AppUser;
import ru.circus.model.Role;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long>, JpaSpecificationExecutor<AppUser> {

    Optional<AppUser> findByUsername(String username);

    Optional<AppUser> findByIdAndRole(Long id, Role role);

    List<AppUser> findByRoleOrderByFullName(Role role);

    boolean existsByUsername(String username);

    long countByRole(Role role);
}
