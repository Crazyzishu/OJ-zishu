package org.zishu.friend.mapper.exam;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.friend.domain.exam.Exam;
import org.zishu.friend.domain.exam.dto.ExamQueryDTO;
import org.zishu.friend.domain.exam.vo.ExamVO;

import java.util.List;

public interface ExamMapper extends BaseMapper<Exam> {

    List<ExamVO> selectExamList(ExamQueryDTO examQueryDTO);

}
