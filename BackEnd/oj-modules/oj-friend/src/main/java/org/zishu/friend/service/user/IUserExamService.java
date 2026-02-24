package org.zishu.friend.service.user;

import org.zishu.common.core.domain.TableDataInfo;
import org.zishu.friend.domain.exam.dto.ExamQueryDTO;

public interface IUserExamService {

    int enter(String token, Long examId);

    TableDataInfo list(ExamQueryDTO examQueryDTO);
}
