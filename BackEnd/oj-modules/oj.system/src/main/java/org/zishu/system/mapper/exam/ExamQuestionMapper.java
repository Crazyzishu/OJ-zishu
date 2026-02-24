package org.zishu.system.mapper.exam;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.system.domain.exam.ExamQuestion;
import org.zishu.system.domain.question.vo.QuestionVO;

import java.util.List;

public interface ExamQuestionMapper extends BaseMapper<ExamQuestion> {

    List<QuestionVO> selectExamQuestionList(Long examId);
}
