package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PhotoUrl;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.PersonOrmEntity;

@Component
public class PersonOrmMapper {

	public Person toDomain(PersonOrmEntity e) {
		return Person.reconstitute(
			e.getId(),
			new Code(e.getPersonCode().toString()),
			new Name(e.getFirstName()),
			new Name(e.getLastName()),
			new Email(e.getEmail()),
			e.getBirthDate(),
			e.getPhoto() != null ? new PhotoUrl(e.getPhoto()) : null,
			e.getAvailabilityState()
		);
	}

	public PersonOrmEntity toOrm(Person domain) {
		return new PersonOrmEntity(
			domain.getPersonCode() != null ? UUID.fromString(domain.getPersonCode().value()) : null,
			domain.getFirstName().value(),
			domain.getLastName().value(),
			domain.getEmail().value(),
			domain.getBirthDate(),
			domain.getPhoto() != null ? domain.getPhoto().value() : null,
			domain.getAvailabilityState()
		);
	}
}
