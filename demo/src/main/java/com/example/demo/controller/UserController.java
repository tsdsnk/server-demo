package com.example.demo.controller;

import com.example.demo.service.HostService;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtil;
import com.example.demo.vo.request.*;
import com.example.demo.vo.response.Response;
import com.example.demo.vo.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;


@RestController
@RequestMapping("/user")
@PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
public class UserController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserService userService;
    @Autowired
    private HostService hostService;

    @PostMapping("/update")
    public Response update(@AuthenticationPrincipal UserPrincipal userPrincipal, @Valid @RequestBody UpdateAccountRequest updateAccountRequest, HttpServletRequest request) {
        if(updateAccountRequest.getUserPassword() != null){
            if (updateAccountRequest.getDisplayName() != null){
                userService.updateAccount(userPrincipal.getUsername(), updateAccountRequest.getUserPassword(), updateAccountRequest.getDisplayName());
            }else {
                userService.updateUserAccountPassword(userPrincipal.getUsername(), updateAccountRequest.getUserPassword());
            }
            jwtUtil.invalidateJwt(request);
        } else if (updateAccountRequest.getDisplayName() != null) {
            userService.updateDisplayName(userPrincipal.getUsername(), updateAccountRequest.getDisplayName());
        }
        return Response.ofSuccess("success");
    }


    @GetMapping("/logout")
    public Response logout(@AuthenticationPrincipal UserPrincipal userPrincipal,HttpServletRequest request) {
        jwtUtil.invalidateJwt(request);
        return Response.ofSuccess("success");
    }

    @GetMapping("/host-info")
    public Response hostInfo(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return Response.ofSuccess(userService.hostInfo(userPrincipal.getUsername()));
    }

    @PostMapping("/apply")
    public Response apply(@AuthenticationPrincipal UserPrincipal userPrincipal, @Valid @RequestBody ApplyRequest applyRequest) {
        return Response.ofSuccess(userService.apply(userPrincipal.getUsername(), applyRequest.getIp(), applyRequest.getHostAccountName(), applyRequest.getHostPassword(), applyRequest.getPortsInDocker()));
    }

    @PostMapping("/revoke")
    public Response revoke(@AuthenticationPrincipal UserPrincipal userPrincipal, @Valid @RequestBody RevokeRequest revokeRequest) {
        userService.revoke(userPrincipal.getUsername(), revokeRequest.getIp());
        return Response.ofSuccess("success");
    }

    @GetMapping("/host-status")
    public Response status(@RequestParam String ip){
        return Response.ofSuccess(hostService.getHostStatusInUserView(ip));
    }


}
