package com.myzhouye.avt.entity;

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
 * @create: 2026-03-27 13:25
 **/
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TicketLog {
    private Long id;
    private String type;       // GENERATE / CONSUME
    private String ticket;
    private String result;     // SUCCESS / INVALID / EXPIRED
    private String clientIp;
    private LocalDateTime createTime;
}
