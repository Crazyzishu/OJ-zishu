package org.zishu.system.service.question;

import org.zishu.system.domain.question.dto.QuestionAddDTO;
import org.zishu.system.domain.question.dto.QuestionEditDTO;
import org.zishu.system.domain.question.dto.QuestionQueryDTO;
import org.zishu.system.domain.question.vo.QuestionDetailVO;
import org.zishu.system.domain.question.vo.QuestionVO;

import java.util.List;

public interface IQuestionService {
    List<QuestionVO> list(QuestionQueryDTO questionQueryDTO);

    boolean add(QuestionAddDTO questionAddDTO);

    QuestionDetailVO detail(Long questionId);

    int edit(QuestionEditDTO questionEditDTO);

    int delete(Long questionId);
}
