package com.security.spring_security.config;

import com.security.spring_security.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader==null || !authHeader.startsWith("Bearer")){
            filterChain.doFilter(request,response); //bypass the request from jwt filter and send to authentication filter
            return;
        }

        final String jwt = authHeader.substring(7);
        final String userName = jwtService.extractUserName(jwt);

        //check if request is authenticated or not, with help authentication filter's security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (userName!=null && authentication==null){
            //Authenticate the request
            UserDetails userDetails = userDetailsService.loadUserByUsername(userName); //will load username from db
            if (jwtService.isTokenValid(jwt,userDetails)){ //check if token is valid
                //Generate and pass the token to next filter UsernamePasswordAuthenticationFilter
                UsernamePasswordAuthenticationToken  authenticationToken = new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); //generate a session id so that next filter can recognize the request

                SecurityContextHolder.getContext().setAuthentication(authenticationToken); //update the security context
            }

        }

        filterChain.doFilter(request,response); // once all done, call the next filter

    }
}
