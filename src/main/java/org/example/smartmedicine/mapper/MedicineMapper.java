package org.example.smartmedicine.mapper;

import org.apache.ibatis.annotations.*;
import org.example.smartmedicine.entity.Medicine;

import java.util.List;

@Mapper
public interface MedicineMapper {

@Insert("insert into medicine(name, description, price, category, image_url) values (#{name}, #{description}, #{price}, #{category}, #{imageUrl})")
    void insert(Medicine medicine);
//    插入一个Medicine对象，不返回

    @Select("select * from medicine")
    List<Medicine> findAll();
//    查询所有药品信息

    @Select("select * from medicine where category = #{category}")
    List<Medicine> findByCategory(String category);
//    通过类型查询药品

    @Select("select * from medicine where name like concat('%', #{name}, '%')")
    List<Medicine> findByName(String name);

    @Select("select * from medicine where category = #{category} and name like concat('%', #{name}, '%')")
    List<Medicine> findByCategoryAndName(@Param("category") String category, @Param("name") String name);
//    @Param是mybatis提供的一个注解，用与多个参数时将名字映射为参数，方便调用

    @Select("select count(*) from medicine")
    int countAll();
//    看总数量，返回整数，用于分页的总页数

    @Select("select count(*) from medicine where category = #{category}")
    int countByCategory(String category);

    @Select("select count(*) from medicine where name like concat('%', #{name}, '%')")
    int countByName(String name);

    @Select("select count(*) from medicine where category = #{category} and name like concat('%', #{name}, '%')")
    int countByCategoryAndName(@Param("category") String category, @Param("name") String name);
//    分类搜索的时候统计总数

    @Select("select * from medicine limit #{offset}, #{pageSize}")
    List<Medicine> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize);
//    offset表示起始位置，pageSize表示每页数量

    @Select("select * from medicine where category = #{category} limit #{offset}, #{pageSize}")
    List<Medicine> findByCategoryAndPage(@Param("category") String category, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("select * from medicine where name like concat('%', #{name}, '%') limit #{offset}, #{pageSize}")
    List<Medicine> findByNameAndPage(@Param("name") String name, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("select * from medicine where category = #{category} and name like concat('%', #{name}, '%') limit #{offset}, #{pageSize}")
    List<Medicine> findByCategoryAndNameAndPage(@Param("category") String category, @Param("name") String name, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Delete("delete from medicine where id = #{id}")
    void delete(int id);

    @Select("select * from medicine where id = #{id}")
    Medicine findById(int id);

    @Update("update medicine set name = #{name}, description = #{description}, price = #{price}, category = #{category}, image_url = #{imageUrl} where id = #{id}")
    void update(Medicine medicine);

    @Insert("<script>" +
            "insert into medicine(name, description, price, category, image_url) values " +
            "<foreach collection='medicines' item='item' separator=','>" +
            "(#{item.name}, #{item.description}, #{item.price}, #{item.category}, #{item.imageUrl})" +
            "</foreach>" +
            "</script>")
    void batchInsert(@Param("medicines") List<Medicine> medicines);
}
/*这串代码是SQL的动态语句，相对于静态语句，这条语句允许传入一个参数，这个参数是一个List，List中的元素是Medicine对象，
运用了增强for循环，将List中的元素插入数据库中。
collection代表一个集合，item代表集合中的元素，separator代表分隔符，这里用的是逗号。
 */
//@Insert是java注解，但是下面的语言是写给mybatis的