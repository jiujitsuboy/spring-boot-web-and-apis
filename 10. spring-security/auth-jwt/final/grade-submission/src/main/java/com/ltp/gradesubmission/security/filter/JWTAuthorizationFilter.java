package com.ltp.gradesubmission.security.filter;

import java.io.IOException;
import java.util.Arrays;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.ltp.gradesubmission.security.SecurityConstants;

public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        /*This if is used to not validate the JWT token, this happen when the user call /register endpoint, so in that case
            there is not need to validate the JWT
         */
        if (header == null || !header.startsWith(SecurityConstants.BEARER)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.replace(SecurityConstants.BEARER, "");
        String user = JWT.require(Algorithm.HMAC512(SecurityConstants.SECRET_KEY))
            .build()
            .verify(token)
            .getSubject();

        /*
          if we use new UsernamePasswordAuthenticationToken(user, null) the isAuthenticated will be set to false and it will call
          our custom AuthenticationManager and for some reason it will not be able to find the user.
          The reason is that this constructor is meant to be called before authentication. So in the constructor, the attribute
          isAuthenticated is set to false.

                                                                           empty list of authorities
          So using the new UsernamePasswordAuthenticationToken(user, null, Arrays.asList()), is will setup isAuthenticated to true, so
          no call to our custom AuthenticationManager.
          On this constructor which is meant to be called after authentication the attribute
          isAuthenticated is set to true by default.
        * */
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, Arrays.asList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
    }
}
