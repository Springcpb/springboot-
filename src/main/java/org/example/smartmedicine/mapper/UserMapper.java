package org.example.smartmedicine.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.smartmedicine.entity.User;   //凡是返回值或者变量用于实体类的都要导包

@Mapper      //springboot管理mybatis用于连接数据库的层面
public interface UserMapper {   //一定要写成interface而不是class

    @Insert("insert into user(username,password,email,role) values (#{username},#{password},#{email},#{role})")
    void register(User user);   //返回类是实体类User型，需要导包,注册的时候用来向数据库插入注册者信息


    @Select("select * from user where username=#{username}")
    User findByUsername(String username);


    @Select("select * from user where role=1")
    java.util.List<User> findAllAdmins();

    @Update("update user set role=#{role} where id=#{id}")
    void updateRole(Integer id, Integer role);

}


