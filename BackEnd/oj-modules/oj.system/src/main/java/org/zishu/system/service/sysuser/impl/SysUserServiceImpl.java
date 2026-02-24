package org.zishu.system.service.sysuser.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.zishu.common.core.constants.Constants;
import org.zishu.common.core.constants.HttpConstants;
import org.zishu.common.core.domain.LoginUser;
import org.zishu.common.core.domain.R;
import org.zishu.common.core.domain.vo.LoginUserVO;
import org.zishu.common.core.enums.ResultCode;
import org.zishu.common.core.enums.UserIdentity;
import org.zishu.common.security.exception.ServiceException;
import org.zishu.common.security.service.TokenService;
import org.zishu.system.domain.sysuser.SysUser;
import org.zishu.system.domain.sysuser.dto.SysUserSaveDTO;
import org.zishu.system.mapper.sysuser.SysUserMapper;
import org.zishu.system.service.sysuser.ISysUserService;
import org.zishu.system.utils.BCryptUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RefreshScope
@Slf4j
public class SysUserServiceImpl implements ISysUserService {


    //调试查看redis是否配置成功
    @Value("${spring.redis.password:NOT_SET}")
    private String redisPassword;

    @Value("${spring.redis.host:NOT_SET}")
    private String redisHost;

    //-------------------------


    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private TokenService tokenService;

    @Value("${jwt.secret}")
    private String secret;


    @Override
    //维护性、性能、安全
    public R<String> login(String userAccount, String password) {

        //-----------
            log.info("========== Redis 配置检查 ==========");
            log.info("Redis Host: {}", redisHost);
            log.info("Redis Password: {}", redisPassword);
            log.info("==================================");
            // ...
        //-----------


        //通过账号去数据库中查询，对应的用户信息
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        //select password from tb_sys_user where user_account = #{userAccount}
        SysUser sysUser = sysUserMapper.selectOne(queryWrapper
                .select(SysUser::getUserId, SysUser::getPassword, SysUser::getNickName)
                .eq(SysUser::getUserAccount, userAccount));

        if (sysUser == null) {
            return R.fail(ResultCode.FAILED_USER_NOT_EXISTS);
        }
        if (BCryptUtils.matchesPassword(password, sysUser.getPassword())) {
            //  jwttoken = 生产jwttoken的方法
            return R.ok(tokenService.createToken(sysUser.getUserId(),
                    secret, UserIdentity.ADMIN.getValue(), sysUser.getNickName(), null));
        }
        return R.fail(ResultCode.FAILED_LOGIN);
    }

    @Override
    public boolean logout(String token) {
        log.info("开始处理退出登录，接收到的token: {}", token);
        
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
            log.info("去除Bearer前缀后的token: {}", token);
        }
        
        log.info("调用tokenService.deleteLoginUser，secret: {}", secret);
        boolean result = tokenService.deleteLoginUser(token, secret);
        log.info("退出登录结果: {}", result);
        
        return result;
    }

    @Override
    public R<LoginUserVO> info(String token) {
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        LoginUser loginUser = tokenService.getLoginUser(token, secret);
        if (loginUser == null) {
            return R.fail();
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setNickName(loginUser.getNickName());
        return R.ok(loginUserVO);
    }

    @Override
    public int add(SysUserSaveDTO sysUserSaveDTO) {
        List<SysUser> sysUserList = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserAccount, sysUserSaveDTO.getUserAccount()));
        //isNotEmpty  不为空返回true
        if (CollectionUtil.isNotEmpty(sysUserList)) {
            //用户已经存在
            //自定义的异常   公共的异常类
            throw new ServiceException(ResultCode.AILED_USER_EXISTS);
        }
        SysUser sysUser = new SysUser();
        sysUser.setUserAccount(sysUserSaveDTO.getUserAccount());
        sysUser.setPassword(BCryptUtils.encryptPassword(sysUserSaveDTO.getPassword()));
        sysUser.setCreateBy(Constants.SYSTEM_USER_ID);
        return sysUserMapper.insert(sysUser);
    }


}
