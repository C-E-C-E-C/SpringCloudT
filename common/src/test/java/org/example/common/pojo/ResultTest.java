package org.example.common.pojo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * 无 Spring、无 Mock 的纯单元测试示例：只测静态工厂方法与字段。
 */
class ResultTest {

    @Test
    void success_setsCode200AndMessage() {
        Result<String> r = Result.success("ok");
        assertEquals(200, r.getCode());
        assertEquals("成功", r.getMessage());
        assertEquals("ok", r.getData());
    }

    @Test
    void fail_setsCode500AndMessageWithoutData() {
        Result<Void> r = Result.fail("业务失败");
        assertEquals(500, r.getCode());
        assertEquals("业务失败", r.getMessage());
        assertNull(r.getData());
    }
}
