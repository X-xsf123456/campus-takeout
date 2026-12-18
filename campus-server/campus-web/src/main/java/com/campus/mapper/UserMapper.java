package com.campus.mapper;

import com.github.pagehelper.Page;
import com.campus.dto.UserPageQueryDTO;
import com.campus.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {

    /**
     * 根据openid查询用户
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 根据手机号查询用户
     */
    @Select("select * from user where phone = #{phone}")
    User getByPhone(String phone);

    /**
     * 根据QQ邮箱查询用户
     */
    @Select("select * from user where email = #{email}")
    User getByEmail(String email);

    /**
     * 根据手机号或QQ邮箱查询用户（密码登录）
     */
    @Select("select * from user where phone = #{account} or email = #{account} limit 1")
    User getByAccount(String account);

    /**
     * 插入数据
     */
    void insert(User user);

    @Select("select * from user where id = #{id}")
    User getById(Long userId);

    /**
     * 根据动态条件统计用户数量
     */
    Integer countByMap(Map map);

    /**
     * 管理端用户分页查询
     */
    Page<User> pageQuery(UserPageQueryDTO userPageQueryDTO);

    /**
     * 修改用户信息
     */
    void update(User user);

    /**
     * 统计用户总数
     */
    @Select("select count(id) from user")
    Integer countAll();

    @Delete("delete from user where id = #{id}")
    void deleteById(Long id);
}
