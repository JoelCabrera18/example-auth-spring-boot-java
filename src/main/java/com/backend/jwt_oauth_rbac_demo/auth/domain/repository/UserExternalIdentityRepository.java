package com.backend.jwt_oauth_rbac_demo.auth.domain.repository;

import com.backend.jwt_oauth_rbac_demo.auth.domain.entity.UserExternalIdentity;

public abstract class UserExternalIdentityRepository {

	public abstract UserExternalIdentity findByProviderAndSubjectId(String provider, String subjectId);

	public abstract void linkIdentityToProfile(UserExternalIdentity identity);
}
