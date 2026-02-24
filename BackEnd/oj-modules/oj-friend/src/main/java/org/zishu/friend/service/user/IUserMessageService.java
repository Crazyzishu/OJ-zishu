package org.zishu.friend.service.user;

import org.zishu.common.core.domain.PageQueryDTO;
import org.zishu.common.core.domain.TableDataInfo;

public interface IUserMessageService {
    TableDataInfo list(PageQueryDTO dto);
}
