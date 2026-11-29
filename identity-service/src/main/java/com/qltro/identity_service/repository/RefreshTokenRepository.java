package com.qltro.identity_service.repository;

import com.qltro.identity_service.entity.RefreshToken;
import com.qltro.identity_service.entity.SysAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByToken(String token);
    public void deleteByAccount(SysAccount sysAccount);
}
