package com.wxbc.xxl.job.auto.core.service;

/**
 * @author chenyong
 * @description xxl-job任务登陆操作服务类
 * @since 2023/04/07 14:28
 */
public interface JobLoginService {

    /**
     * 登陆
     */
    void login();

    /**
     * 获取Cookie
     * @return Cookie
     */
    String getCookie();
}
