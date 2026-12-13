package com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Implementación en memoria de {@link PersonRepository} para pruebas de unidad.
 */
public class InMemoryPersonRepository extends PersonRepository {

	private final Map<Code, Person> byCode = new HashMap<>();

	public void add(Person person) {
		byCode.put(person.getPersonCode(), person);
	}

	@Override
	public Optional<Person> findById(Long personId) {
		return byCode.values().stream()
			.filter(p -> personId.equals(p.getPersonId()))
			.findFirst();
	}

	@Override
	public Optional<Person> findByCode(Code personCode) {
		return Optional.ofNullable(byCode.get(personCode));
	}

	@Override
	public Person create(Person person) {
		byCode.put(person.getPersonCode(), person);
		return person;
	}
}
