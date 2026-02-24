package org.zishu.system.mapper.exam;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.system.domain.exam.Exam;
import org.zishu.system.domain.exam.dto.ExamQueryDTO;
import org.zishu.system.domain.exam.vo.ExamVO;

import java.util.List;

public interface ExamMapper extends BaseMapper<Exam> {

    List<ExamVO> selectExamList(ExamQueryDTO examQueryDTO);

}
