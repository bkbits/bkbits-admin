package com.bkbits.admin.controller;

import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.Controller;
import org.noear.solon.annotation.Mapping;
import org.noear.solon.validation.annotation.Valid;

@Slf4j
@Api("个人中心")
@Controller
@Mapping("/api/my")
@Valid
public class MyController {

}
