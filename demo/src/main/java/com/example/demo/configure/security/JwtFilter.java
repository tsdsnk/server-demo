package com.example.demo.configure.security;

import cn.hutool.json.JSONUtil;
import com.example.demo.base.constant.ResponseStatus;
import com.example.demo.configure.ApplicationConfig;
import com.example.demo.dao.JwtDao;
import com.example.demo.exception.JsonException;
import com.example.demo.service.AuthorizeService;
import com.example.demo.utils.JwtUtil;
import com.example.demo.vo.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private JwtConfig jwtConfig;

    @Autowired
    private AuthorizeService authorizeService;

    @Autowired
    ApplicationConfig  applicationConfig;

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain) throws ServletException, IOException {
        if(isIgnored(httpServletRequest)){
            filterChain.doFilter(httpServletRequest,httpServletResponse);
            return;
        }
        try {


            String jwt = jwtUtil.getJwt(httpServletRequest);
            if(jwt!=null){
                String accountName = jwtUtil.getAccountNameFromJWT(jwt);
                UserDetails userDetails = authorizeService.loadUserByUsername(accountName);
                UsernamePasswordAuthenticationToken authentication =  new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));

                SecurityContextHolder.getContext().setAuthentication(authentication);

            }
        } catch (Exception e) {
            renderJson(httpServletResponse, Response.ofException(new JsonException(ResponseStatus.UNAUTHORIZED, "Unauthorized")));
        }
        try{
            filterChain.doFilter(httpServletRequest,httpServletResponse);
        }catch (Exception e){
            renderJson(httpServletResponse, Response.ofException(new JsonException(ResponseStatus.BAD_REQUEST, "Bad Request")));
        }
    }

    private boolean isIgnored(HttpServletRequest httpServletRequest) {
        String path = httpServletRequest.getServletPath();
        for (String ignore: jwtConfig.getIgnorePath()) {
            if (path.equals(ignore)) {
                return true;
            }
        }
        return false;
    }

    private void renderJson(HttpServletResponse response, Response data) throws IOException {
        response.setHeader("Access-Control-Allow-Origin", applicationConfig.getFrontend());
        response.setHeader("Access-Control-Allow-Methods", "*");
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        response.getWriter().write(JSONUtil.toJsonStr(data));
    }
}
