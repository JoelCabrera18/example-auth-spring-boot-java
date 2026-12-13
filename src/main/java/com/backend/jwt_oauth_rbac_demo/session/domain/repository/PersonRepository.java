package com.backend.jwt_oauth_rbac_demo.session.domain.repository;

import java.util.Optional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Puerto de salida: lectura de la entidad de apoyo Person.
 */
public abstract class PersonRepository {

	public abstract Optional<Person> findById(Long personId);

	public abstract Optional<Person> findByCode(Code personCode);

	public abstract Person create(Person person);
}
