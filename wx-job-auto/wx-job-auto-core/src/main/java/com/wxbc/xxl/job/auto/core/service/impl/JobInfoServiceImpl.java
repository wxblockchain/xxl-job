package com.wxbc.xxl.job.auto.core.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.wxbc.xxl.job.auto.core.config.XxlJobAutoConfigProperties;
import com.wxbc.xxl.job.auto.core.model.XxlJobInfo;
import com.wxbc.xxl.job.auto.core.service.JobInfoService;
import com.wxbc.xxl.job.auto.core.service.JobLoginService;
import com.wxbc.xxl.job.auto.core.util.MyBeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author chenyong
 * @description 任务信息操作实现类
 * @since 2023/04/07 14:49
 */
@Service
@Slf4j
public class JobInfoServiceImpl implements JobInfoService {

    @Resource
    XxlJobAutoConfigProperties properties;


    private String adminAddresses;

    @PostConstruct
    private void init(){
        this.adminAddresses = properties.getAdmin().getAddresses();
    }


    @Autowired
    private JobLoginService jobLoginService;

    @Override
    public List<XxlJobInfo> getJobInfo(Integer jobGroupId, String executorHandler) {
        String url = adminAddresses + "/jobinfo/pageList";
        HttpResponse response = HttpRequest.post(url)
                .form("jobGroup", jobGroupId)
                .form("executorHandler", executorHandler)
                .form("triggerStatus", -1)
                .cookie(jobLoginService.getCookie())
                .execute();

        String body = response.body();
        JSONArray array = JSONUtil.parse(body).getByPath("data", JSONArray.class);

        return array.stream()
                .map(o -> JSONUtil.toBean((JSONObject) o, XxlJobInfo.class))
                .collect(Collectors.toList());
    }

    @Override
    public Integer addJobInfo(XxlJobInfo xxlJobInfo) {
        String url = adminAddresses + "/jobinfo/add";
        Map<String, Object> paramMap = MyBeanUtil.beanToMap(xxlJobInfo);
        log.info("add jobInfo paramMap[{}]", paramMap);
        HttpResponse response = HttpRequest.post(url)
                .form(paramMap)
                .cookie(jobLoginService.getCookie())
                .execute();

        JSON json = JSONUtil.parse(response.body());
        Object code = json.getByPath("code");
        if (code.equals(200)) {
            return Convert.toInt(json.getByPath("content"));
        }else{
            log.error("add jobInfo error! massage[{}]", json.getByPath("msg"));
            throw new RuntimeException(""+json.getByPath("msg"));
        }

    }


    @Override
    public Boolean updateJobInfo(XxlJobInfo xxlJobInfo) {
        String url = adminAddresses + "/jobinfo/update";
        Map<String, Object> paramMap = MyBeanUtil.beanToMap(xxlJobInfo);

        paramMap.remove("addTime");
        paramMap.remove("updateTime");
        paramMap.remove("glueUpdatetime");
        log.info("update jobInfo paramMap[{}]", paramMap);
        HttpResponse response = HttpRequest.post(url)
                .form(paramMap).timeout(30000)
                .cookie(jobLoginService.getCookie())
                .execute();

        JSON json = JSONUtil.parse(response.body());
        Object code = json.getByPath("code");
        if (code.equals(200)) {
            return true;
        }else{

            log.error("update jobInfo error! message[{}]", json.getByPath("msg"));
            throw new RuntimeException(""+json.getByPath("msg"));
        }
    }

    @Override
    public void stopJobInfo(int id) {
        String url = adminAddresses + "/jobinfo/stop";
        HttpResponse response = HttpRequest.post(url).timeout(30000)
                .form("id", id)
                .cookie(jobLoginService.getCookie())
                .execute();

        JSON json = JSONUtil.parse(response.body());
        Object code = json.getByPath("code");
        if (!code.equals(200)) {
            log.error("stop jobInfo error! message[{}]", json.getByPath("msg"));
            throw new RuntimeException(""+json.getByPath("msg"));
        }

    }

    @Override
    public List<XxlJobInfo> getJobsByGroupId(int jobGroupId) {
        String url = adminAddresses + "/jobinfo/pageList";
        HttpResponse response = HttpRequest.post(url).timeout(30000)
                .form("jobGroup", jobGroupId)
                .form("triggerStatus", -1)
                .form("length", 2000)
                .cookie(jobLoginService.getCookie())
                .execute();

        String body = response.body();
        JSONArray array = JSONUtil.parse(body).getByPath("data", JSONArray.class);
        if(array!=null&&array.size()>0) {
            return array.stream()
                    .map(o -> JSONUtil.toBean((JSONObject) o, XxlJobInfo.class))
                    .collect(Collectors.toList());
        }else {
            return new ArrayList<>();
        }
    }


}
