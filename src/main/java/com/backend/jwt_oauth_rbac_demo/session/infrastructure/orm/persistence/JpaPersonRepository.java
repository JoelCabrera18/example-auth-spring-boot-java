package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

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
		return springRepository.findByPersonCode(personCode.value()).map(mapper::toDomain);
	}
}
