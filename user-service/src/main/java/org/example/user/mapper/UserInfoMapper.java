package org.example.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.user.entity.UserInfo;

/**
 * 用户信息数据访问层。
 */
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
}