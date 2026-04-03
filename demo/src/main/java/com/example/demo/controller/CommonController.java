package com.example.demo.controller;

import com.example.demo.base.BaseException;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtil;
import com.example.demo.vo.request.LoginRequest;
import com.example.demo.vo.response.Login;
import com.example.demo.vo.response.Response;
import com.example.demo.vo.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/")
public class CommonController {

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Response login(@Valid @RequestBody LoginRequest loginRequest) throws BaseException{
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUserAccountName(), loginRequest.getUserPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.createJwt(loginRequest.getRememberMe(), authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return Response.ofSuccess(new Login(jwt, userPrincipal.getDisplayName(), userPrincipal.getRole()));
    }

}
