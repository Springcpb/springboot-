package org.example.smartmedicine.service;


import org.example.smartmedicine.entity.User;
import org.example.smartmedicine.mapper.UserMapper;
import org.example.smartmedicine.util.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean register(User user) {
        if(userMapper.findByUsername(user.getUsername())!=null) {
            return false;   //数据库中存在相同的名字返回空
        }
        if(user.getRole() == null) {
            user.setRole(0);    //将其设置为普通用户
        }
        String encryptedPassword = passwordEncoder.encode(user.getPassword());
//        获取加密后的密码
        user.setPassword(encryptedPassword);
        userMapper.register(user);
        return true;        //将机密后的密码存入数据库，并且返回true
    }
    
    public User login(User user) {
        User u = userMapper.findByUsername(user.getUsername());
        if(u != null && passwordEncoder.matches(user.getPassword(), u.getPassword())) {
            return u;
//            用来判断输入密码和数据库密码是否一致，这个matches比的就是原密码与密文密码是否一致，在这里是用户传入的和数据库中的，刚刚好
        }
        return null;
    }

    public User loginWithRole(User user, Integer role) {
        User u = userMapper.findByUsername(user.getUsername());
        if(u != null && u.getRole().equals(role) && passwordEncoder.matches(user.getPassword(), u.getPassword())) {
            return u;
        }
        return null;
    }
//根据mapper层返回的user对象判断用户是否是管理员

    public boolean isAdmin(User user) {
        return user != null && user.getRole() != null && user.getRole() == 1;
    }

    public List<User> findAllAdmins() {
        return userMapper.findAllAdmins();
    }

    public void updateRole(Integer id, Integer role) {
        userMapper.updateRole(id, role);
    }
}
