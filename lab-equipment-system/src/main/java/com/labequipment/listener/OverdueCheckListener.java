package com.labequipment.listener;

import com.labequipment.util.OverdueChecker;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.Calendar;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 在应用启动时安排每日午夜执行的逾期检查任务。
 */
@WebListener
public class OverdueCheckListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "OverdueCheckerThread");
            t.setDaemon(true);
            return t;
        });

        // 计算到下一个午夜的延迟（毫秒）
        long initialDelay = computeInitialDelayToNextMidnight();
        long period = TimeUnit.DAYS.toMillis(1);

        // 将 Runnable 包装为可执行任务
        OverdueChecker checker = new OverdueChecker();

        scheduler.scheduleAtFixedRate(checker, initialDelay, period, TimeUnit.MILLISECONDS);
        System.out.println("OverdueCheckListener: 已安排每日逾期检查任务，首次延迟(ms)=" + initialDelay);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    private long computeInitialDelayToNextMidnight() {
        Calendar next = Calendar.getInstance();
        next.add(Calendar.DAY_OF_YEAR, 1);
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        return next.getTimeInMillis() - System.currentTimeMillis();
    }
}
