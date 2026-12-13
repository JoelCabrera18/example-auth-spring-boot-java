package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.PersonOrmEntity;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.mappers.PersonOrmMapper;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence.SpringPersonRepository;

@Repository
public class JpaPersonRepository extends PersonRepository {

	private final SpringPersonRepository springRepository;
	private final PersonOrmMapper mapper;

	public JpaPersonRepository(SpringPersonRepository springRepository, PersonOrmMapper mapper) {
		this.springRepository = springRepository;
		this.mapper = mapper;
	}

	@Override
	public Optional<Person> findById(Long personId) {
		return springRepository.findById(personId).map(mapper::toDomain);
	}

	@Override
	public Optional<Person> findByCode(Code personCode) {
		return springRepository.findByPersonCode(UUID.fromString(personCode.value())).map(mapper::toDomain);
	}

	@Override
	public Person create(Person person) {
		PersonOrmEntity entity = mapper.toOrm(person);
		PersonOrmEntity saved = springRepository.save(entity);
		return mapper.toDomain(saved);
	}
}
