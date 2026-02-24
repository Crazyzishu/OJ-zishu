package org.zishu.friend.mapper.message;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.friend.domain.message.MessageText;
import org.zishu.friend.domain.message.vo.MessageTextVO;

import java.util.List;

public interface MessageTextMapper extends BaseMapper<MessageText> {

    List<MessageTextVO> selectUserMsgList(Long userId);
}
