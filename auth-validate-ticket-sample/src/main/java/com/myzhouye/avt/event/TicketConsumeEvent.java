package com.myzhouye.avt.event;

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
 * @description:
 * @author: 那条蠢鱼
 * @create: 2026-03-27 13:22
 **/
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TicketConsumeEvent extends ApplicationEvent {
    private final String ticket;
    private final String result;
    private final String clientIp;

    public TicketConsumeEvent(String ticket, String result, String clientIp) {
        super(ticket);
        this.ticket = ticket;
        this.result = result;
        this.clientIp = clientIp;
    }
}
