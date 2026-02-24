package org.zishu.friend.controller.user;

import org.zishu.common.core.constants.HttpConstants;
import org.zishu.common.core.controller.BaseController;
import org.zishu.common.core.domain.R;
import org.zishu.common.core.domain.vo.LoginUserVO;
import org.zishu.friend.domain.user.dto.UserDTO;
import org.zishu.friend.domain.user.dto.UserUpdateDTO;
import org.zishu.friend.domain.user.vo.UserVO;
import org.zishu.friend.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/friend/user")
public class UserController extends BaseController {

    @Autowired
    private IUserService userService;

    //  /user/sendCode
    @PostMapping("sendCode")
    public R<Void> sendCode(@RequestBody UserDTO userDTO) {
        return toR(userService.sendCode(userDTO)) ;
    }

    // /code/login
    //  post
    @PostMapping("/code/login")
    public R<String> codeLogin(@RequestBody UserDTO userDTO) {
        return R.ok(userService.codeLogin(userDTO.getPhone(), userDTO.getCode()));
    }

    @DeleteMapping("/logout")
    public R<Void> logout(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return toR(userService.logout(token));
    }

    @GetMapping("/info")
    public R<LoginUserVO> info(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        return userService.info(token);
    }

    @GetMapping("/detail")
    public R<UserVO> detail() {
        return R.ok(userService.detail());
    }

    @PutMapping("/edit")
    public R<Void> edit(@RequestBody UserUpdateDTO userUpdateDTO) {
        return toR(userService.edit(userUpdateDTO));
    }

    @PutMapping("/head-image/update")
    public R<Void> updateHeadImage(@RequestBody UserUpdateDTO userUpdateDTO) {
        return toR(userService.updateHeadImage(userUpdateDTO.getHeadImage()));
    }

    // 固定验证码模式下，这些专用接口已不再需要
    // 原有的 /sendCode 和 /code/login 接口已足够使用
}