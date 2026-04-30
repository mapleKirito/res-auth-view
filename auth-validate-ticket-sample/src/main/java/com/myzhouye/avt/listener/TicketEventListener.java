package com.myzhouye.avt.listener;

/***
 *                    _ooOoo_
 *                   o8888888o
 *                   88" . "88
 *                   (| -_- |)
 *                    O\ = /O
 *                ____/`---'\____
 *              .   ' \\| |// `.
 *               / \\||| : |||// \
 *             / _||||| -:- |||||- \
 *               | | \\\ - /// | |
 *             | \_| ''\---/'' | |
 *              \ .-\__ `-` ___/-. /
 *           ___`. .' /--.--\ `. . __
 *        ."" '< `.___\_<|>_/___.' >'"".
 *       | | : `- \`.;`\ _ /`;.`/ - ` : | |
 *         \ \ `-. \_ __\ /__ _/ .-` / /
 * ======`-.____`-.___\_____/___.-`____.-'======
 *                    `=---='
 *
 * .............................................
 *          佛祖保佑             永无BUG
 */

/**
 * @program: auth-validate-ticket-sample
 * @description: 事件监听→入内存队列
 * @author: 那条蠢鱼
 * @create: 2026-03-27 13:23
 **/
import com.myzhouye.avt.entity.TicketLog;
import com.myzhouye.avt.event.TicketConsumeEvent;
import com.myzhouye.avt.event.TicketGenerateEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
@RequiredArgsConstructor
public class TicketEventListener {

    public static final BlockingQueue<TicketLog> LOG_QUEUE = new LinkedBlockingQueue<>(100000);

    @Async
    @EventListener
    public void handleGenerate(TicketGenerateEvent event) {
        TicketLog log = new TicketLog();
        log.setType("GENERATE");
        log.setTicket(event.getTicket());
        log.setCreateTime(LocalDateTime.now());
        LOG_QUEUE.offer(log);
    }

    @Async
    @EventListener
    public void handleConsume(TicketConsumeEvent event) {
        TicketLog log = new TicketLog();
        log.setType("CONSUME");
        log.setTicket(event.getTicket());
        log.setResult(event.getResult());
        log.setClientIp(event.getClientIp());
        log.setCreateTime(LocalDateTime.now());
        LOG_QUEUE.offer(log);
    }
}
