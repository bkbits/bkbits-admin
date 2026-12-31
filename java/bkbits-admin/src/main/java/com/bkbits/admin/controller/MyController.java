package com.bkbits.admin.controller;

import com.bkbits.admin.sys.mapper.UserMapper;
import com.bkbits.admin.sys.pojo.UpdateMyInfoDTO;
import com.bkbits.admin.sys.pojo.UserAddUpdateDTO;
import com.bkbits.admin.sys.pojo.UserUpdateDTO;
import com.bkbits.admin.sys.pojo.UserVO;
import com.bkbits.admin.sys.service.UserService;
import com.bkbits.auth.LoginUtil;
import com.bkbits.core.Result;
import com.bkbits.dbo.entity.User;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.*;
import org.noear.solon.validation.annotation.Valid;
import org.noear.solon.validation.annotation.Validated;

@Slf4j
@Api("个人中心")
@Controller
@Mapping("/api/my")
@Valid
public class MyController {
    @Inject
    private UserService userService;

    @Mapping("/info")
    public Result<UserVO> getInfo() {
        return Result.ok(UserMapper.INSTANCE.toVO(userService.getByUserId(LoginUtil.getLoginUserId())));
    }

    @Post
    @Mapping("/update")
    public Result<Void> update(@Validated @Body UpdateMyInfoDTO dto) {
        User user = UserMapper.INSTANCE.toEntity(dto);
        user.setUserId(LoginUtil.getLoginUserId());
        userService.update(user);
        return Result.ok();
    }
}
