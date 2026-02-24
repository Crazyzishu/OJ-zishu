package org.zishu.job.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.zishu.job.domain.message.Message;
import org.zishu.job.mapper.message.MessageMapper;
import org.zishu.job.service.IMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

    @Override
    public boolean batchInsert(List<Message> messageList) {
        return saveBatch(messageList);
    }
}
