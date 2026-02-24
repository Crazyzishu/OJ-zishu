package org.zishu.system.service.exam;

import org.zishu.system.domain.exam.dto.ExamAddDTO;
import org.zishu.system.domain.exam.dto.ExamEditDTO;
import org.zishu.system.domain.exam.dto.ExamQueryDTO;
import org.zishu.system.domain.exam.dto.ExamQuestAddDTO;
import org.zishu.system.domain.exam.vo.ExamDetailVO;
import org.zishu.system.domain.exam.vo.ExamVO;

import java.util.List;

public interface IExamService {

    List<ExamVO> list(ExamQueryDTO examQueryDTO);

    String add(ExamAddDTO examAddDTO);

    boolean questionAdd(ExamQuestAddDTO examQuestAddDTO);

    int questionDelete(Long examId, Long questionId);

    ExamDetailVO detail(Long examId);

    int edit(ExamEditDTO examEditDTO);

    int delete(Long examId);

    int publish(Long examId);

    int cancelPublish(Long examId);
}
