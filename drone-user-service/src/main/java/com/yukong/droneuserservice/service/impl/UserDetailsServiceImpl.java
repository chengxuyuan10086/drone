package com.yukong.droneuserservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yukong.droneuserservice.pojo.entity.DroneUser;
import com.yukong.droneuserservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        DroneUser user = userService.getOne(new QueryWrapper<DroneUser>()
                .lambda().eq(DroneUser::getName, username));

        if(user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 根据用户角色设置不同的权限
        List<GrantedAuthority> authorities = new ArrayList<>();

        switch(user.getRole()) {
            case 0: // 管理员
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                authorities.add(new SimpleGrantedAuthority("ROLE_MERCHANT"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
            case 1: // 商家
                authorities.add(new SimpleGrantedAuthority("ROLE_MERCHANT"));
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
            case 2: // 普通用户
            default:
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                break;
        }

        return new org.springframework.security.core.userdetails.User(
                user.getName(),
                user.getPassword(),
                authorities);
    }
}
