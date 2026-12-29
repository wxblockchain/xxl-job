package com.xxl.job.adminbiz;

import com.xxl.job.admin.core.thread.JobScheduleHelper;
import groovy.util.logging.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <p>描述</p>
 *
 * @author chenyong
 * @since 2024/8/30
 **/
public class TimeWheelTest {
    private  static Map<Integer, List<Integer>> ringData = new ConcurrentHashMap<>();
    private static Logger logger = LoggerFactory.getLogger(TimeWheelTest.class);

    static {
        new Thread(new Runnable() {
            int j;

            @Override
            public void run() {
                while (true) {
                    j++;
                    if (j  == Integer.MAX_VALUE) {  // true at Integer.MAX_VALUE
                        break;
                    }
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        Thread.currentThread().interrupt();
                    }
                    List<Integer> ringItemData = new ArrayList<>();
                    int nowSecond = Calendar.getInstance().get(Calendar.SECOND);   // 避免处理耗时太长，跨过刻度，向前校验一个刻度；
                    for (int i = 0; i < 2; i++) {
                        List<Integer> tmpData = ringData.remove( (nowSecond+60-i)%60 );
                        if (tmpData != null) {
                            ringItemData.addAll(tmpData);
                        }
                    }
                    System.out.println("> xxl-job, schedule time-wheel : " + nowSecond + " = " + ringItemData);
                }
            }
        }).start();
    }
    private static void pushTimeRing(int ringSecond, int jobId){
        // push async ring
        List<Integer> ringItemData = ringData.get(ringSecond);
        if (ringItemData == null) {
            ringItemData = new ArrayList<Integer>();
            ringData.put(ringSecond, ringItemData);
        }
        ringItemData.add(jobId);

        System.out.println(">>>>>>>>>>> xxl-job, schedule push time-ring : " + ringSecond + " = " + Arrays.asList(ringItemData) );
    }

    public static void main(String[] args) {
        pushTimeRing(10,1);
        pushTimeRing(20,2);
        pushTimeRing(70,3);
    }
}
