package org.zishu.system.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.system.domain.user.User;
import org.zishu.system.domain.user.dto.UserQueryDTO;
import org.zishu.system.domain.user.vo.UserVO;

import java.util.List;

public interface UserMapper extends BaseMapper<User> {
    List<UserVO> selectUserList(UserQueryDTO userQueryDTO);
}
