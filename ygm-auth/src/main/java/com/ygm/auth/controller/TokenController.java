package com.ygm.auth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.ygm.auth.domain.vo.LoginVo;
import com.ygm.auth.form.RegisterBody;
import com.ygm.auth.service.IAuthStrategy;
import com.ygm.auth.service.UserLoginService;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.domain.model.LoginBody;
import com.ygm.common.core.utils.ValidatorUtils;
import com.ygm.common.encrypt.annotation.ApiEncrypt;
import com.ygm.common.json.utils.JsonUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * token 控制
 *
 * @author Lion Li
 */
@Slf4j
@RequiredArgsConstructor
@RestController
public class TokenController {


    private final UserLoginService loginService;

    /**
     * 登录方法
     *
     * @param body 登录信息
     * @return 结果
     */
    @ApiEncrypt
    @PostMapping("/login")
    public R<LoginVo> login(@RequestBody String body) {
        LoginBody loginBody = JsonUtils.parseObject(body, LoginBody.class);
        ValidatorUtils.validate(loginBody);
        // 授权类型和客户端id
        assert loginBody != null;
        String grantType = loginBody.getGrantType();
        // 登录
        LoginVo loginVo = IAuthStrategy.login(body, grantType);
        return R.ok(loginVo);
    }

    /**
     * 用户注册
     */
    @ApiEncrypt
    @PostMapping("/register")
    public R<Void> register(@Validated @RequestBody RegisterBody user) {
        loginService.register(user);
        return R.ok();
    }

}
