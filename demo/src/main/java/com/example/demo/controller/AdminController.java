package com.example.demo.controller;

import com.example.demo.service.AdminService;
import com.example.demo.service.HostService;
import com.example.demo.utils.JwtUtil;
import com.example.demo.vo.UserAccount;
import com.example.demo.vo.filter.ApplicationFilter;
import com.example.demo.vo.filter.HostFilter;
import com.example.demo.vo.filter.UserAccountFilter;
import com.example.demo.vo.request.HostRequest;
import com.example.demo.vo.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;
    @Autowired
    private HostService hostService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/application/info")
    public Response applicationInfo(@RequestBody ApplicationFilter filter){
        return Response.ofSuccess(adminService.getApplications(filter));
    }

    @PostMapping("/application/approve")
    public Response approve(@RequestParam String accountName, @RequestParam String ip){
        adminService.approve(accountName, ip);
        return Response.ofSuccess("success");
    }

    @PostMapping("/application/reject")
    public Response reject(@RequestParam String accountName, @RequestParam String ip){
        adminService.reject(accountName, ip);
        return Response.ofSuccess("success");
    }

    @PostMapping("/host/info")
    public Response hostInfo(@RequestBody HostFilter filter){
        return Response.ofSuccess(adminService.getHosts(filter));
    }

    @PostMapping("/host/add")
    public Response addHost(@RequestBody @Valid HostRequest request){
        adminService.addHost(request.toHost(), request.toHostAdminAccount());
        return Response.ofSuccess("success");
    }

    @PostMapping("/host/delete")
    public Response deleteHost(@RequestParam String ip){
        adminService.deleteHost(ip);
        return Response.ofSuccess("success");
    }

    @PostMapping("/host/update")
    public Response updateHost(@RequestBody @Valid HostRequest request){
        adminService.updateHost(request.toHost(), request.toHostAdminAccount());
        return  Response.ofSuccess("success");
    }

    @PostMapping("/user/info")
    public Response userInfo(@RequestBody UserAccountFilter filter){
        return Response.ofSuccess(adminService.getUsers(filter));
    }

    @PostMapping("/user/add")
    public Response addUser(@RequestBody @Valid UserAccount userAccount){
        adminService.addUser(userAccount);
        return Response.ofSuccess("success");
    }

    @PostMapping("/user/update")
    public Response updateUser(@RequestBody @Valid UserAccount userAccount){
        adminService.updateUser(userAccount);
        try{
            jwtUtil.invalidateJwtByAccountName(userAccount.getUserAccountName());
        }catch (Exception ignored){}
        return Response.ofSuccess("success");
    }

    @PostMapping("/user/delete")
    public Response deleteUser(@RequestParam String userAccountName){
        adminService.deleteUser(userAccountName);
        try{
            jwtUtil.invalidateJwtByAccountName(userAccountName);
        }catch (Exception ignored){}
        return Response.ofSuccess("success");
    }

    @PostMapping("/host/status")
    public Response hostStatus(@RequestParam String ip){
        return Response.ofSuccess(hostService.getHostStatusInAdminView(ip));
    }


}
