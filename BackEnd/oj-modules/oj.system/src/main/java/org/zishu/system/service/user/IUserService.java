package org.zishu.system.service.user;

import org.zishu.system.domain.user.dto.UserDTO;
import org.zishu.system.domain.user.dto.UserQueryDTO;
import org.zishu.system.domain.user.vo.UserVO;

import java.util.List;

public interface IUserService {

    List<UserVO> list(UserQueryDTO userQueryDTO);

    int updateStatus(UserDTO userDTO);
}
