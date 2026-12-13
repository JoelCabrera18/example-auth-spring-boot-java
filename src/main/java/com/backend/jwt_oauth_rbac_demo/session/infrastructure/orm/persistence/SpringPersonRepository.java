package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.PersonOrmEntity;

@Repository
public interface SpringPersonRepository extends JpaRepository<PersonOrmEntity, Long> {

	Optional<PersonOrmEntity> findByPersonCode(UUID personCode);
}
