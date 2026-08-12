package com.nexus.identity.application;

import com.nexus.identity.domain.AppleIdentity;

public interface AppleIdentityTokenVerifier {

    AppleIdentity verify(String identityToken);
}
