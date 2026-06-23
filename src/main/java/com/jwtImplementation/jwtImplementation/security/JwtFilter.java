package com.jwtImplementation.jwtImplementation.security;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.jwtImplementation.jwtImplementation.service.CustomUserDetailsService;

@Component
public class JwtFilter extends OncePerRequestFilter{

    @Autowired
    private JwtUtil jwtUtil;

    // public JwtFilter(JwtUtil jwtUtil){
    //     this.jwtUtil = jwtUtil;
    // }

    @Autowired
    private CustomUserDetailsService userDetailsService;


    @Override
    public void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain
                    )throws ServletException, IOException{

        String authHeader = request.getHeader("Authorization");

        if(authHeader!=null && authHeader.startsWith("Bearer ")){

            String token = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);
            
            if(username!=null && SecurityContextHolder.getContext().getAuthentication()==null){

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if(jwtUtil.validateToken(token,userDetails)){
                    UsernamePasswordAuthenticationToken auth = 
                            new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                            );
                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(auth);
                }

            }
        }

        filterChain.doFilter(request,response);
    }

}
