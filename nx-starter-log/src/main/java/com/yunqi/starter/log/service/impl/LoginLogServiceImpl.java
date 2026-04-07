package com.yunqi.starter.log.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunqi.starter.log.entity.SysLoginLog;
import com.yunqi.starter.log.event.LoginLogEvent;
import com.yunqi.starter.log.mapper.SysLoginLogMapper;
import com.yunqi.starter.log.service.LoginLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 登录日志服务实现
 *
 * @author nx
 */
@Slf4j
@Service
public class LoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLog> implements LoginLogService {

    @Async
    @Override
    public void saveLoginLog(LoginLogEvent loginLogEvent) {
        try {
            SysLoginLog loginLog = new SysLoginLog();
            loginLog.setLoginId(loginLogEvent.getLoginId());
            loginLog.setUserName(loginLogEvent.getUserName());
            loginLog.setIpaddr(loginLogEvent.getIpaddr());
            loginLog.setLoginLocation(loginLogEvent.getLoginLocation());
            loginLog.setBrowser(loginLogEvent.getBrowser());
            loginLog.setOs(loginLogEvent.getOs());
            loginLog.setStatus(loginLogEvent.getStatus());
            loginLog.setMsg(loginLogEvent.getMsg());
            loginLog.setLoginTime(loginLogEvent.getLoginTime());
            loginLog.setLoginType(loginLogEvent.getLoginType());

            // 如果没有设置登录时间，使用当前时间
            if (loginLog.getLoginTime() == null) {
                loginLog.setLoginTime(new Date());
            }

            save(loginLog);
            log.debug("登录日志保存成功: loginId={}, userName={}", loginLog.getLoginId(), loginLog.getUserName());
        } catch (Exception e) {
            log.error("登录日志保存失败: error={}", e.getMessage(), e);
        }
    }

    @Override
    public void cleanLoginLog(int days) {
        if (days < 0) {
            return;
        }
        try {
            // 计算截止日期
            java.time.LocalDateTime deadline = java.time.LocalDateTime.now().minusDays(days);
            Date deadlineDate = java.sql.Timestamp.valueOf(deadline);

            // 使用 MyBatis Plus 条件删除
            lambdaUpdate()
                    .lt(SysLoginLog::getLoginTime, deadlineDate)
                    .remove();

            log.info("登录日志清理完成: 清理{}天前的日志", days);
        } catch (Exception e) {
            log.error("登录日志清理失败: error={}", e.getMessage(), e);
        }
    }
}
