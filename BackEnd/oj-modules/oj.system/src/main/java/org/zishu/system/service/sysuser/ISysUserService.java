package org.zishu.system.service.sysuser;

import org.zishu.common.core.domain.R;
import org.zishu.common.core.domain.vo.LoginUserVO;
import org.zishu.system.domain.sysuser.dto.SysUserSaveDTO;

public interface ISysUserService {
    R<String> login(String userAccount, String password);

    boolean logout(String token);

    R<LoginUserVO> info(String token);

    int add(SysUserSaveDTO sysUserSaveDTO);
}
