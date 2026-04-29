package com.school.mgmt.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Internal ping
 *
 * <p>仅用于服务存活检查,非业务接口,<b>不</b>进前端接口文档。
 *
 * <p><b>权限要求:</b>公开
 * <p><b>错误码段:</b>无
 *
 * @author school-mgmt
 * @since Step 1+2
 * @deprecated 仅供运维 ping 使用,不暴露给前端
 */
@Deprecated
@RestController
@RequestMapping("/api")
public class HelloController {

    /** @deprecated 见类级注释,仅供运维 ping 使用。 */
    @Deprecated
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "ok");
        result.put("data", "pong");
        return result;
    }
}