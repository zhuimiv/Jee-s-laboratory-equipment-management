package com.labequipment.util;

import com.labequipment.dao.BorrowRecordDAO;

/**
 * OverdueChecker: 负责调用 DAO 将逾期借用记录标记为 overdue。
 * 由 ServletContextListener 在应用启动时安排定时任务调用。
 */
public class OverdueChecker implements Runnable {

    private final BorrowRecordDAO borrowRecordDAO = new BorrowRecordDAO();

    @Override
    public void run() {
        try {
            int updated = borrowRecordDAO.markOverdue();
            System.out.println("OverdueChecker: 标记为逾期的记录数量 = " + updated + " (执行时间: " + new java.util.Date() + ")");
        } catch (Throwable t) {
            System.err.println("OverdueChecker 执行出错: " + t.getMessage());
            t.printStackTrace();
        }
    }
}
