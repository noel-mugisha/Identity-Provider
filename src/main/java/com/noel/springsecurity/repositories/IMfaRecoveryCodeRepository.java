package com.noel.springsecurity.repositories;

import com.noel.springsecurity.entities.MfaRecoveryCode;
import com.noel.springsecurity.entities.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IMfaRecoveryCodeRepository extends JpaRepository<MfaRecoveryCode, UUID> {

    Optional<MfaRecoveryCode> findByUserAndCodeHash(User user, String codeHash);

    void deleteByUser(User user);
}
