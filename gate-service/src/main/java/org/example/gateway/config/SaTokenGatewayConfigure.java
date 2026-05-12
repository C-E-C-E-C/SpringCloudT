package org.example.gateway.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SaTokenGatewayConfigure {

    @Bean
    public SaReactorFilter saReactorFilter() {
        return new SaReactorFilter()
                .addInclude("/**")
                .addExclude("/favicon.ico")
                .addExclude("/api/user-info/login")
                .addExclude("/api/user-info/register")
                .addExclude("/api/user-info/reset-password")
                .addExclude("/api/email-code/**")
                .setAuth(obj -> {
                    SaRouter.match("/api/order/**", StpUtil::checkLogin);
                    SaRouter.match("/api/order-item/**", StpUtil::checkLogin);
                    SaRouter.match("/api/cart/**", StpUtil::checkLogin);
                    SaRouter.match("/api/user-info/logout", StpUtil::checkLogin);
                    // status 接口用于前端登录态探测，不在网关层强制拦截
                })
                .setError(e -> {
                    if (e instanceof NotLoginException) {
                        return SaResult.error("请先登录").setCode(401);
                    }
                    return SaResult.error(e.getMessage() == null ? "鉴权失败" : e.getMessage()).setCode(500);
                });
    }
}
