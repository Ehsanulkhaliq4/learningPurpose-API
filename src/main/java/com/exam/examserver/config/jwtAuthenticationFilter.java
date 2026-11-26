package com.exam.examserver.config;


import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class jwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private JwtUtils jwtUtils;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

       final String requestTokenHeader = request.getHeader("Authorization");
       if (requestTokenHeader == null || !requestTokenHeader.startsWith("Bearer ")) {
           filterChain.doFilter(request, response);
           return;
       }

       String jwtToken = requestTokenHeader.substring(7);
       String username=null;
       try {
           username = this.jwtUtils.extractUsername(jwtToken);
       }catch (ExpiredJwtException e){
           System.out.println("Jwt Token Has Been Expired!!!");
       }catch (Exception e){
           System.out.println("Error Founded in Jwt: " + e.getMessage());
       }
       //Validate
       if (username != null && SecurityContextHolder.getContext().getAuthentication()==null){
           final UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
           if (this.jwtUtils.validateToken(jwtToken,userDetails)){
               //token is valid
               UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken=
                       new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
               usernamePasswordAuthenticationToken
                       .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
               SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
           }
       }
       filterChain.doFilter(request,response);
    }
}
