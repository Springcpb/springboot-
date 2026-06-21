//这个包就是密码加密的工具类，用于对密码进行加密，防止密码明文保存在数据库中，密码被破解
package org.example.smartmedicine.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

//encode（）方法将明文加密成密文，matches（）方法用于判断明文密码是否与加密密码一致

@Component
public class PasswordEncoder {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//密码编译加密工具

    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
//    传入原始密码，返回密文密码

    public boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
//    布尔类来判断原始密码是否与密文密码匹配
}
