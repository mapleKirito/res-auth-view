package com.myzhouye.avt.schedule;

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
 * @description: 定时批量入库
 * @author: 那条蠢鱼
 * @create: 2026-03-27 13:23
 **/
import com.myzhouye.avt.entity.TicketLog;
import com.myzhouye.avt.listener.TicketEventListener;
import com.myzhouye.avt.mapper.TicketLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TicketLogBatchWriter {

    private final TicketLogMapper ticketLogMapper;

    @Scheduled(fixedRate = 1000)
    public void batchWrite() {
        List<TicketLog> list = new ArrayList<>(500);
        TicketEventListener.LOG_QUEUE.drainTo(list, 500);
        if (!list.isEmpty()) {
            ticketLogMapper.batchInsert(list);
        }
    }
}
