package com.ems.repository;

import com.ems.entity.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmployeeId(Long employeeId);

    @Query("SELECT u FROM UserAccount u LEFT JOIN FETCH u.employee WHERE u.username = :username")
    Optional<UserAccount> findByUsernameWithEmployee(@Param("username") String username);

    Page<UserAccount> findByActive(boolean active, Pageable pageable);
}
