package org.zishu.friend.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.friend.domain.exam.vo.ExamRankVO;
import org.zishu.friend.domain.exam.vo.ExamVO;
import org.zishu.friend.domain.user.UserExam;

import java.util.List;


public interface UserExamMapper extends BaseMapper<UserExam> {

    List<ExamVO> selectUserExamList(Long userId);

    List<ExamRankVO> selectExamRankList(Long examId);

}