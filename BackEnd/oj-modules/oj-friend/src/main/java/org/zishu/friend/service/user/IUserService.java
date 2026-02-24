package org.zishu.friend.service.user;

import org.zishu.common.core.domain.R;
import org.zishu.common.core.domain.vo.LoginUserVO;
import org.zishu.friend.domain.user.dto.UserDTO;
import org.zishu.friend.domain.user.dto.UserUpdateDTO;
import org.zishu.friend.domain.user.vo.UserVO;

public interface IUserService {
    boolean sendCode(UserDTO userDTO);

    String codeLogin(String phone, String code);

    boolean logout(String token);

    R<LoginUserVO> info(String token);

    UserVO detail();

    int edit(UserUpdateDTO userUpdateDTO);

    int updateHeadImage(String headImage);
}
