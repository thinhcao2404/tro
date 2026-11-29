package com.qltro.identity_service.repository;

import com.qltro.identity_service.entity.SysAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SysAccountRepository extends JpaRepository<SysAccount,Long> {
    boolean existsByUsername(String username);
    Optional<SysAccount> findByUsername(String username);


    Optional<SysAccount> findByTenantId(Long id);
}
