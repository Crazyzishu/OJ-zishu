package org.zishu.friend.service.exam;

import org.zishu.common.core.domain.TableDataInfo;
import org.zishu.friend.domain.exam.dto.ExamQueryDTO;
import org.zishu.friend.domain.exam.dto.ExamRankDTO;
import org.zishu.friend.domain.exam.vo.ExamVO;

import java.util.List;

public interface IExamService {

    List<ExamVO> list(ExamQueryDTO examQueryDTO);

    TableDataInfo redisList(ExamQueryDTO examQueryDTO);

    TableDataInfo rankList(ExamRankDTO examRankDTO);

    String getFirstQuestion(Long examId);

    String preQuestion(Long examId, Long questionId);

    String nextQuestion(Long examId, Long questionId);
}
