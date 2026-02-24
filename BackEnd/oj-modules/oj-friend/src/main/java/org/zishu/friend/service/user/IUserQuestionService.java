package org.zishu.friend.service.user;

import org.zishu.api.domain.vo.UserQuestionResultVO;
import org.zishu.common.core.domain.R;
import org.zishu.friend.domain.user.dto.UserSubmitDTO;

public interface IUserQuestionService {
    R<UserQuestionResultVO> submit(UserSubmitDTO submitDTO);

    boolean rabbitSubmit(UserSubmitDTO submitDTO);

    UserQuestionResultVO exeResult(Long examId, Long questionId, String currentTime);
}
