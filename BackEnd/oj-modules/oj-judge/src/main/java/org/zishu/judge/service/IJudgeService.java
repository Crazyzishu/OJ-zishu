package org.zishu.judge.service;

import org.zishu.api.domain.dto.JudgeSubmitDTO;
import org.zishu.api.domain.vo.UserQuestionResultVO;

public interface IJudgeService {
    UserQuestionResultVO doJudgeJavaCode(JudgeSubmitDTO judgeSubmitDTO);
}
