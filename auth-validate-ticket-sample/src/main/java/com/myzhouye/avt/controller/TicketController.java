package com.myzhouye.avt.controller;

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
 * @description: 发票、验票接口
 * @author: 那条蠢鱼
 * @create: 2026-03-27 13:20
 **/
import com.myzhouye.avt.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ticket")
@RequiredArgsConstructor
@Tag(name = "票接口", description = "票接口")
@Slf4j
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/generate")
    @Operation(summary = "获取票", description = "获取票")
    public ResponseEntity<String> generate() {
        String ticket = ticketService.generate();
        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/consumeTicket")
    @Operation(summary = "验证票", description = "验证票")
    public ResponseEntity<Void> consume(@RequestParam String ticket, HttpServletRequest request) {
        log.info("consume ticket: {}", ticket);
        String ip = getClientIp(request);
        boolean ok = ticketService.consume(ticket, ip);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.status(403).build();
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || ip.isBlank()) ip = request.getRemoteAddr();
        return ip;
    }
}
