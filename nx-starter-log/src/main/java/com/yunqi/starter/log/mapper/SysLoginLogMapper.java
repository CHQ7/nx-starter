package com.yunqi.starter.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunqi.starter.log.entity.SysLoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志 Mapper
 *
 * @author nx
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {
}
