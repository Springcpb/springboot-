//实体类，相当于一个模版，可以帮助new新对象的模版

package org.example.smartmedicine.entity;

import lombok.Data; //springboot提供的一个工具包

@Data   // lombok中能自动生成实体类的getter、setter、equals等方法减少代码量,有着快速new对象的功效
public class User {
    private  Integer id;    //Integer就是int的升级体，可以存null
    private String username;
    private String password;
    private String email;
    private Integer role;
}
