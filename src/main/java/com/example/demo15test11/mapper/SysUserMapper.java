package com.example.demo15test11.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo15test11.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 无需写方法，BaseMapper已包含：selectById、selectOne、insert等
    // 我们需要通过userNo查询用户，用MyBatis-Plus的条件构造器即可
    // 自定义查询：根据账号+角色（数字）查用户
    // 注意：这里role是数字（1=学生，2=管理员）
    SysUser selectByUserNoAndRole(
            @Param("userNo") String userNo,
            @Param("role") Integer role
    );
}
