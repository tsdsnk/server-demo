package com.example.demo.service;

import com.example.demo.dao.JwtDao;
import com.example.demo.dao.UserAccountDao;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
public class AuthorizeService implements UserDetailsService {
    @Autowired
    private UserAccountDao dao;

    @Override
    public UserDetails loadUserByUsername(String s) throws UsernameNotFoundException {
        UserAccount account = dao.selectByName(s);
        if (account == null) {
            throw new UsernameNotFoundException("Unknown user");
        }
        return new UserPrincipal(account);
    }
}
