package org.zishu.job.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.zishu.job.domain.user.UserScore;
import org.zishu.job.domain.user.UserSubmit;

import java.util.List;
import java.util.Set;

public interface UserSubmitMapper extends BaseMapper<UserSubmit> {

//    where examId in(1,2,3)
    List<UserScore> selectUserScoreList(Set<Long> examIdSet);

    List<Long> selectHostQuestionList();
}
