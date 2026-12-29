package com.wxbc.xxl.job.auto.core.service.impl;


import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.wxbc.xxl.job.auto.core.config.XxlJobAutoConfigProperties;
import com.wxbc.xxl.job.auto.core.model.XxlJobGroup;
import com.wxbc.xxl.job.auto.core.service.JobGroupService;
import com.wxbc.xxl.job.auto.core.service.JobLoginService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author chenyong
 * @description 执行器任务处理实现类
 * @since 2023/04/07 14:50
 */
@Service
@Slf4j
public class JobGroupServiceImpl implements JobGroupService {

    @Resource
    XxlJobAutoConfigProperties properties;

    private String adminAddresses;

    private String appName;

    private String title;
    private String groupName;

    /*
     * 执行器地址类型：0=自动注册、1=手动录入
     * */
    private Integer addressType;

    /*
     * 执行器地址列表，多地址逗号分隔(手动录入)
     * */
    private String addressList;

    @Resource
    private JobLoginService jobLoginService;


    /**
     * 初始化数据
     */
    @PostConstruct
    private void init(){
        this.adminAddresses=properties.getAdmin().getAddresses();
        this.appName=properties.getExecutor().getAppname();
        this.groupName=properties.getExecutor().getGroupName();
        this.title=properties.getExecutor().getTitle();
        this.addressType=properties.getExecutor().getAddressType();
        this.addressList=properties.getExecutor().getAddressList();
    }

    @Override
    public List<XxlJobGroup> getJobGroup() {
        String url = adminAddresses + "/jobgroup/pageList";
        HttpResponse response = HttpRequest.post(url).timeout(30000)
                .form("appname", appName)
                .form("groupName", groupName)
                .cookie(jobLoginService.getCookie())
                .execute();

        String body = response.body();
        JSONArray array = JSONUtil.parse(body).getByPath("data", JSONArray.class);

        return array.stream()
                .map(o -> JSONUtil.toBean((JSONObject) o, XxlJobGroup.class))
                .collect(Collectors.toList());
    }

    @Override
    public boolean autoRegisterGroup() {
        String url = adminAddresses + "/jobgroup/save";
        HttpRequest httpRequest = HttpRequest.post(url).timeout(30000)
                .form("appname", appName)
                .form("groupName", groupName)
                .form("title", title);

        httpRequest.form("addressType", addressType);
        if (addressType.equals(1)) {
            if (Strings.isBlank(addressList)) {
                throw new RuntimeException("手动录入模式下,执行器地址列表不能为空");
            }
            httpRequest.form("addressList", addressList);
        }

        HttpResponse response = httpRequest.cookie(jobLoginService.getCookie())
                .execute();
        JSON json = JSONUtil.parse(response.body());
        Object code = json.getByPath("code");
        if(!code.equals(200)){
            log.error(">>>>>>>>>>> xxl-job auto register group fail!msg[{}]",json.getByPath("msg"));
            throw new RuntimeException(""+json.getByPath("msg"));
        }
        return true;
    }

    @Override
    public boolean preciselyCheck() {
        List<XxlJobGroup> jobGroup = getJobGroup();
        Optional<XxlJobGroup> has = jobGroup.stream()
                .filter(xxlJobGroup -> xxlJobGroup.getAppname().equals(appName)
                        &&xxlJobGroup.getGroupName().equals(groupName))
                .findAny();
        return has.isPresent();
    }


}
