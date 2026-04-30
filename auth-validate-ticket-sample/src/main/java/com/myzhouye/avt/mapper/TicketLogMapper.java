package com.myzhouye.avt.mapper;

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
import com.myzhouye.avt.entity.TicketLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TicketLogMapper {
    @Insert({
            "<script>",
            "INSERT INTO ticket_log(type, ticket, result, client_ip, create_time) VALUES ",
            "<foreach collection='list' item='log' separator=','>",
            "(#{log.type}, #{log.ticket}, #{log.result}, #{log.clientIp}, #{log.createTime})",
            "</foreach>",
            "</script>"
    })
    int batchInsert(@Param("list") List<TicketLog> logs);
}
