package com.ygm.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.hutool.core.util.ObjectUtil;
import com.ygm.user.api.RemoteUserService;
import com.ygm.user.api.model.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import com.ygm.auth.domain.vo.LoginVo;
import com.ygm.auth.form.RegisterBody;
import com.ygm.auth.form.SmsLoginBody;
import com.ygm.auth.service.IAuthStrategy;
import com.ygm.auth.service.UserLoginService;
import com.ygm.common.core.constant.Constants;
import com.ygm.common.core.constant.GlobalConstants;
import com.ygm.common.core.enums.LoginType;
import com.ygm.common.core.enums.UserType;
import com.ygm.common.core.exception.user.CaptchaExpireException;
import com.ygm.common.core.utils.MessageUtils;
import com.ygm.common.core.utils.StringUtils;
import com.ygm.common.core.utils.ValidatorUtils;
import com.ygm.common.json.utils.JsonUtils;
import com.ygm.common.redis.utils.RedisUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;

/**
 * 短信认证策略
 *
 * @author Michelle.Chung
 */
@Slf4j
@Service("sms" + IAuthStrategy.BASE_NAME)
@RequiredArgsConstructor
public class SmsAuthStrategy implements IAuthStrategy {

    private final UserLoginService loginService;

    @DubboReference
    private RemoteUserService remoteUserService;

    @Override
    public LoginVo login(String body) {
        SmsLoginBody loginBody = JsonUtils.parseObject(body, SmsLoginBody.class);
        ValidatorUtils.validate(loginBody);
        String phone = loginBody.getPhonenumber();
        String smsCode = loginBody.getSmsCode();
        LoginUser user = remoteUserService.getUserInfoByPhone(phone);
        String code = RedisUtils.getCacheObject(GlobalConstants.CAPTCHA_CODE_KEY + phone);
        if (ObjectUtil.isNull(user) && StringUtils.isNotBlank(code) && code.equals(smsCode)){
            RegisterBody registerBody = RegisterBody.builder()
                    .userType(UserType.USER.getUserType())
                    .username(phone)
                    .phone(phone)
                    .build();
            loginService.register(registerBody);
        }
        loginService.checkLogin(LoginType.SMS, user.getUsername(), () -> !validateSmsCode(phone, smsCode));

        SaLoginParameter model = new SaLoginParameter();
        // 自定义分配 不同用户体系 不同 token 授权时间 不设置默认走全局 yml 配置
        // 例如: 后台用户30分钟过期 app用户1天过期

        // 生成token
        LoginHelper.login(user, model);

        LoginVo loginVo = new LoginVo();
        loginVo.setAccessToken(StpUtil.getTokenValue());
        loginVo.setExpireIn(StpUtil.getTokenTimeout());
        return loginVo;
    }

    /**
     * 校验短信验证码
     */
    private boolean validateSmsCode(String phone, String smsCode) {
        String code = RedisUtils.getCacheObject(GlobalConstants.CAPTCHA_CODE_KEY + phone);
        if (StringUtils.isBlank(code)) {
            loginService.recordLogininfor(phone, Constants.LOGIN_FAIL, MessageUtils.message("user.jcaptcha.expire"));
            throw new CaptchaExpireException();
        }
        return code.equals(smsCode);
    }


}
