package org.example.smartmedicine.controller;

import org.example.smartmedicine.entity.User;
import org.example.smartmedicine.service.UserService;
import org.example.smartmedicine.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;

import jakarta.mail.MessagingException;
import java.util.HashMap;
import java.util.Map;

@Controller //标记这是控制器，springboot告诉浏览器这是前端请求
public class UserController {

    @Autowired  //自动注入，会自动new出来一个userService对象，可以帮助controller实现UserService逻辑功能
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @GetMapping("/login")
    public String loginPage(){
        return "login";
    }

    @PostMapping ("/login")
//    前端提交表单，将表单提交给controller，controller接收表单数据，封装成user对象，调用service逻辑功能，返回结果给前端
    public String login(User user, Model model, HttpSession session, Integer role){
        if(role == null) {
            role = 0;
        }
//        session是一个对话对象，用于在用户登录后保存用户信息
//        model一个工具类，用于后端向前端传递信息比如错误提示
//        role由于接收前端接收的角色值
//        HttpSession对象，相当于一个键值对容器，用于保存用户信息，比如用户名、密码、角色等，可以是实现如果没有登录则不能到达首页，即请求拦截
        
        User u = userService.loginWithRole(user, role);
//        会调用service的loginWithRole方法，返回用户对象u
        session.setAttribute("user", u);
//        将登录结果存到session中无论是否登陆成功，都有下面来进行处理
        if(u != null){
            return "redirect:/medicine";
        }else{
            model.addAttribute("msg","用户名、密码或角色错误");
            return "login";
        }
    }

    @GetMapping("/register")    //代开页面，会返回register的页面
    public String registerPage(){
        return "register";
    }

    @PostMapping("/register")
    public String register(User user, Model model, HttpSession session, String captcha){
        if(captcha == null || captcha.trim().isEmpty()) {
            model.addAttribute("msg", "请输入验证码");
            return "register";
        }
        
        String email = (String) session.getAttribute("captchaEmail");
        if(email == null || !email.equals(user.getEmail())) {
            model.addAttribute("msg", "请先发送验证码到当前邮箱");
            return "register";
        }
        
        if(!emailService.verifyCaptcha(email, captcha)) {
            model.addAttribute("msg", "验证码错误或已过期");
            return "register";
        }
        
        boolean flag=userService.register(user);
        if(flag){
            emailService.removeCaptcha(email);
            session.removeAttribute("captchaEmail");
            return "redirect:/login";
        }else{
            model.addAttribute("msg","用户名已存在"); //flag为false，即是service中判断已有相同名字用户
            return "register";      //既然第一次注册失败，返回从新注册页面
        }
    }

    @GetMapping("/admin/users")
//    当有有人访问/admin/users，则执行GetMapping中的方法
//    则判断当前用户是否是管理员，不是则返回登录页面，是管理员则返回用户列表页面
    public String manageUsers(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
//        从session中获取名user的信息，“current现在的”
        if(currentUser == null || !userService.isAdmin(currentUser)) {
            return "redirect:/login";
        }
        model.addAttribute("admins", userService.findAllAdmins());
        return "admin/users";
    }
//    admins是标签，userService.findAllAdmins()是键值对，返回用户列表页面

    @PostMapping("/admin/setRole")
    public String setRole(Integer userId, Integer role, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if(currentUser == null || !userService.isAdmin(currentUser)) {
            return "redirect:/login";
        }
//        来判断当前用户是否是管理员，若是则拥有修改他人的权利，不是则返回登录页面。
        userService.updateRole(userId, role);
//        将指定ID的role新字段更新，即被设置为管理员或者普通用户
        return "redirect:/admin/users";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
//退出登录方法，只需要session一个变量即可

    @PostMapping("/sendCaptcha")
    @ResponseBody
//    告诉spring将返回值转成JSON
    public Map<String, Object> sendCaptcha(String email, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        if (email == null || email.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "邮箱不能为空");
            return result;
        }

        try {
            emailService.sendCaptcha(email);
            session.setAttribute("captchaEmail", email);
            result.put("success", true);
            result.put("message", "验证码已发送，请查收邮箱");
        } catch (MessagingException e) {
            result.put("success", false);
            result.put("message", "发送失败：" + e.getMessage());
        }
        
        return result;
    }
}





