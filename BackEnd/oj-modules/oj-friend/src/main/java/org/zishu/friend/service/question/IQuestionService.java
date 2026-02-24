package org.zishu.friend.service.question;

import org.zishu.common.core.domain.TableDataInfo;
import org.zishu.friend.domain.question.dto.QuestionQueryDTO;
import org.zishu.friend.domain.question.vo.QuestionDetailVO;
import org.zishu.friend.domain.question.vo.QuestionVO;

import java.util.List;

public interface IQuestionService {

    TableDataInfo list(QuestionQueryDTO questionQueryDTO);

    List<QuestionVO> hotList();

    QuestionDetailVO detail(Long questionId);

    String preQuestion(Long questionId);

    String nextQuestion(Long questionId);
}
