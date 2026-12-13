package com.backend.jwt_oauth_rbac_demo.auth.domain.repository;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;

public abstract class PersonRepository {

	public abstract boolean existsByEmail(Email email);

	public abstract Person findByEmail(Email email);

	public abstract Person create(Person person);
}
