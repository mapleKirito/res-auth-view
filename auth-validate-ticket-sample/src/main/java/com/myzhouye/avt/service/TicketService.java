package com.myzhouye.avt.service;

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
 * @create: 2026-03-27 13:24
 **/
import com.myzhouye.avt.event.TicketConsumeEvent;
import com.myzhouye.avt.event.TicketGenerateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketService {

    private final StringRedisTemplate redisTemplate;
    private final ApplicationEventPublisher eventPublisher;

    private static final String PREFIX = "kk:ticket:";
    private static final long TTL_MINUTES = 5;

    /**
     * 票生成规则：
     * 1.生成uuid
     * 2.生成6位随机数
     * 3.将uuid和随机数拼接起来，作为票号，结构:随机数前2位+uuid+随机数后4位
     * 4.uuid组装rediskey,存储生成的随机6位数
     * @return
     */
    public String generate() {
        String ticket1 = UUID.randomUUID().toString().replace("-", "");
        String numStr = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
        String key = PREFIX + ticket1;
        redisTemplate.opsForValue().set(key, numStr, TTL_MINUTES, TimeUnit.MINUTES);
        String ticket=numStr.substring(0, 2) + ticket1 + numStr.substring(2);
        eventPublisher.publishEvent(new TicketGenerateEvent(ticket));
        return ticket;
    }

    public boolean consume(String ticket, String clientIp) {
        //先验证ticket长度
        if(StringUtils.hasText(ticket)&&ticket.length()!=38) {
        eventPublisher.publishEvent(new TicketConsumeEvent(ticket, "INVALID", clientIp));
            return false;
        }

        String ticket1 = ticket.substring(2, 34);      // 索引 2~34：32位UUID
        String numFront = ticket.substring(0, 2);            // 前2位随机数
        String numBack = ticket.substring(34);               // 后4位随机数
        String numStr = numFront + numBack;           // 拼接回完整6位
        log.debug("提取的 ticket1：" + ticket1);
        log.debug("提取的 numStr：" + numStr);
        String key = PREFIX + ticket1;
        // Lua 脚本保证原子性：GET + DEL 一步完成
        String script = "local v = redis.call('GET', KEYS[1]) if v then redis.call('DEL', KEYS[1]) end return v";
        DefaultRedisScript<String> redisScript = new DefaultRedisScript<>();
        redisScript.setScriptText(script);
        redisScript.setResultType(String.class);
        String checkNumStr = redisTemplate.execute(redisScript, java.util.Collections.singletonList(key));
        //redis6.0可以使用getAndDelete方法
//        String checkNumStr = redisTemplate.opsForValue().getAndDelete(key);
        boolean success = StringUtils.hasText(checkNumStr)&&checkNumStr.equals(numStr);
        String result = success ? "SUCCESS" : "INVALID";
        eventPublisher.publishEvent(new TicketConsumeEvent(ticket, result, clientIp));
        return success;
    }
}
