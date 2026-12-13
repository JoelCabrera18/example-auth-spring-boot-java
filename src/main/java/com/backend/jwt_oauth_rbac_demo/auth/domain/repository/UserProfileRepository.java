package com.backend.jwt_oauth_rbac_demo.auth.domain.repository;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.UserProfile;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;

public abstract class UserProfileRepository {

	public abstract boolean existsByEmail(Email email);

	public abstract UserProfile findByEmail(Email email);

	public abstract UserProfile findById(String id);

	public abstract UserProfile create(UserProfile userProfile);
}
