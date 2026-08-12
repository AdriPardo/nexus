package com.nexus.party.infrastructure.security;

import com.nexus.shared.domain.DomainException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class PartyGuestAuthenticationFilter extends OncePerRequestFilter {

    private final PartyGuestTokenService partyGuestTokenService;

    public PartyGuestAuthenticationFilter(PartyGuestTokenService partyGuestTokenService) {
        this.partyGuestTokenService = partyGuestTokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
                try {
                    PartyGuestTokenService.GuestTokenClaims claims = partyGuestTokenService.parse(authorization.substring(7));
                    AuthenticatedGuest principal = new AuthenticatedGuest(claims.roomId(), claims.participantId(), claims.guestId());
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        AuthorityUtils.createAuthorityList("ROLE_PARTY_GUEST")
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (DomainException ignored) {
                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
