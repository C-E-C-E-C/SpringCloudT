package org.example.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.common.pojo.Result;
import org.example.user.entity.UserAddress;
import org.example.user.service.UserAddressService;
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
 * 用户收货地址控制层。
 */
@RestController
@RequestMapping("/api/user-address")
@Tag(name = "用户收货地址管理")
public class UserAddressController {

    private final UserAddressService userAddressService;

    public UserAddressController(UserAddressService userAddressService) {
        this.userAddressService = userAddressService;
    }

    /**
     * 新增地址。
     */
    @PostMapping
    @Operation(summary = "新增用户收货地址")
    public Result<Boolean> save(@RequestBody UserAddress userAddress) {
        return Result.success(userAddressService.save(userAddress));
    }

    /**
     * 修改地址。
     */
    @PutMapping
    @Operation(summary = "修改用户收货地址")
    public Result<Boolean> update(@RequestBody UserAddress userAddress) {
        if (userAddress.getId() == null) {
            return Result.fail("地址ID不能为空");
        }
        return Result.success(userAddressService.updateById(userAddress));
    }

    /**
     * 根据ID查询地址。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询用户收货地址")
    public Result<UserAddress> getById(@PathVariable(name = "id") Integer id) {
        return Result.success(userAddressService.getById(id));
    }

    /**
     * 分页查询地址。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询用户收货地址")
    public Result<Page<UserAddress>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "userId", required = false) Integer userId) {
        return Result.success(userAddressService.pageUserAddress(pageNum, pageSize, userId));
    }

    /**
     * 删除地址。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户收货地址")
    public Result<Boolean> delete(@PathVariable(name = "id") Integer id) {
        return Result.success(userAddressService.removeById(id));
    }
}