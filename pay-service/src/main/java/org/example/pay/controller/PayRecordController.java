package org.example.pay.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.pay.entity.PayRecord;
import org.example.pay.service.PayRecordService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付记录控制层。
 */
@RestController
@RequestMapping("/api/pay-record")
@Tag(name = "支付记录管理")
public class PayRecordController {

    private final PayRecordService payRecordService;

    public PayRecordController(PayRecordService payRecordService) {
        this.payRecordService = payRecordService;
    }

    /**
     * 新增支付记录。
     */
    @PostMapping
    @Operation(summary = "新增支付记录")
    public Result<Boolean> save(@RequestBody PayRecord payRecord) {
        return Result.success(payRecordService.save(payRecord));
    }

    /**
     * 修改支付记录。
     */
    @PutMapping
    @Operation(summary = "修改支付记录")
    public Result<Boolean> update(@RequestBody PayRecord payRecord) {
        if (payRecord.getId() == null) {
            return Result.fail("支付ID不能为空");
        }
        return Result.success(payRecordService.updateById(payRecord));
    }

    /**
     * 根据ID查询支付记录。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询支付记录")
    public Result<PayRecord> getById(@PathVariable(name = "id") Long id) {
        return Result.success(payRecordService.getById(id));
    }

    /**
     * 分页查询支付记录。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询支付记录")
    public Result<Page<PayRecord>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "orderNo", required = false) String orderNo,
            @RequestParam(name = "userId", required = false) Integer userId,
            @RequestParam(name = "payStatus", required = false) Integer payStatus) {
        return Result.success(payRecordService.pagePayRecord(pageNum, pageSize, orderNo, userId, payStatus));
    }

    /**
     * 删除支付记录。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除支付记录")
    public Result<Boolean> delete(@PathVariable(name = "id") Long id) {
        return Result.success(payRecordService.removeById(id));
    }
}