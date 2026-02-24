package org.zishu.friend.service.user.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSON;
import org.zishu.api.RemoteJudgeService;
import org.zishu.api.domain.UserExeResult;
import org.zishu.api.domain.dto.JudgeSubmitDTO;
import org.zishu.api.domain.vo.UserQuestionResultVO;
import org.zishu.common.core.constants.Constants;
import org.zishu.common.core.domain.R;
import org.zishu.common.core.enums.ProgramType;
import org.zishu.common.core.enums.QuestionResType;
import org.zishu.common.core.enums.ResultCode;
import org.zishu.common.core.utils.ThreadLocalUtil;
import org.zishu.common.security.exception.ServiceException;
import org.zishu.friend.domain.question.Question;
import org.zishu.friend.domain.question.QuestionCase;
import org.zishu.friend.domain.question.es.QuestionES;
import org.zishu.friend.domain.user.UserSubmit;
import org.zishu.friend.domain.user.dto.UserSubmitDTO;
import org.zishu.friend.elasticsearch.QuestionRepository;
import org.zishu.friend.mapper.question.QuestionMapper;
import org.zishu.friend.mapper.user.UserSubmitMapper;
import org.zishu.friend.rabbit.JudgeProducer;
import org.zishu.friend.service.user.IUserQuestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class UserQuestionServiceImpl implements IUserQuestionService {

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private UserSubmitMapper userSubmitMapper;

    @Autowired
    private RemoteJudgeService remoteJudgeService;

    @Autowired
    private JudgeProducer judgeProducer;

    @Override
    public R<UserQuestionResultVO> submit(UserSubmitDTO submitDTO) {
        Integer programType = submitDTO.getProgramType();
        if (ProgramType.JAVA.getValue().equals(programType)) {
            //按照java逻辑处理
            JudgeSubmitDTO judgeSubmitDTO = assembleJudgeSubmitDTO(submitDTO);
            return remoteJudgeService.doJudgeJavaCode(judgeSubmitDTO);
        }
        throw new ServiceException(ResultCode.FAILED_NOT_SUPPORT_PROGRAM);
    }

    @Override
    public boolean rabbitSubmit(UserSubmitDTO submitDTO) {
        Integer programType = submitDTO.getProgramType();
        if (ProgramType.JAVA.getValue().equals(programType)) {
            //按照java逻辑处理
            JudgeSubmitDTO judgeSubmitDTO = assembleJudgeSubmitDTO(submitDTO);
            judgeProducer.produceMsg(judgeSubmitDTO);
            return true;
        }
        throw new ServiceException(ResultCode.FAILED_NOT_SUPPORT_PROGRAM);
    }

    @Override
    public UserQuestionResultVO exeResult(Long examId, Long questionId, String currentTime) {
        Long userId = ThreadLocalUtil.get(Constants.USER_ID, Long.class);
        UserSubmit userSubmit = userSubmitMapper.selectCurrentUserSubmit(userId, examId, questionId, currentTime);
        UserQuestionResultVO resultVO = new UserQuestionResultVO();
        if (userSubmit == null) {
            resultVO.setPass(QuestionResType.IN_JUDGE.getValue());
        } else {
            resultVO.setPass(userSubmit.getPass());
            resultVO.setExeMessage(userSubmit.getExeMessage());
            if (StrUtil.isNotEmpty(userSubmit.getCaseJudgeRes())) {
                resultVO.setUserExeResultList(JSON.parseArray(userSubmit.getCaseJudgeRes(), UserExeResult.class));
            }
        }
        return resultVO;
    }

    private JudgeSubmitDTO assembleJudgeSubmitDTO(UserSubmitDTO submitDTO) {
        Long questionId = submitDTO.getQuestionId();
        QuestionES questionES = questionRepository.findById(questionId).orElse(null);
        JudgeSubmitDTO judgeSubmitDTO = new JudgeSubmitDTO();
        if (questionES != null) {
            BeanUtil.copyProperties(questionES, judgeSubmitDTO);
        } else {
            Question question = questionMapper.selectById(questionId);
            BeanUtil.copyProperties(question, judgeSubmitDTO);
            questionES = new QuestionES();
            BeanUtil.copyProperties(question, questionES);
            questionRepository.save(questionES);
        }
        judgeSubmitDTO.setUserId(ThreadLocalUtil.get(Constants.USER_ID, Long.class));
        judgeSubmitDTO.setExamId(submitDTO.getExamId());
        judgeSubmitDTO.setProgramType(submitDTO.getProgramType());
        judgeSubmitDTO.setUserCode(codeConnect(submitDTO.getUserCode(), questionES.getMainFuc()));
        // 安全解析questionCase，添加容错处理
        List<QuestionCase> questionCaseList;
        String questionCaseStr = questionES.getQuestionCase();
        if (StrUtil.isBlank(questionCaseStr)) {
            questionCaseList = new ArrayList<>();
        } else {
            try {
                // 检查是否为有效的JSON数组格式
                if (questionCaseStr.trim().startsWith("[")) {
                    questionCaseList = JSONUtil.toList(questionCaseStr, QuestionCase.class);
                } else {
                    // 如果不是JSON数组，创建一个默认的测试用例
                    QuestionCase defaultCase = new QuestionCase();
                    defaultCase.setInput("");
                    defaultCase.setOutput("");
                    questionCaseList = Collections.singletonList(defaultCase);
                }
            } catch (Exception e) {
                // 解析失败时创建默认测试用例
                QuestionCase defaultCase = new QuestionCase();
                defaultCase.setInput("");
                defaultCase.setOutput("");
                questionCaseList = Collections.singletonList(defaultCase);
                log.warn("解析questionCase失败，使用默认测试用例: {}", e.getMessage());
            }
        }
        List<String> inputList = questionCaseList.stream().map(QuestionCase::getInput).toList();
        judgeSubmitDTO.setInputList(inputList);
        List<String> outputList = questionCaseList.stream().map(QuestionCase::getOutput).toList();
        judgeSubmitDTO.setOutputList(outputList);
        return judgeSubmitDTO;
    }

    private String codeConnect(String userCode, String mainFunc) {
        // 检查用户代码是否已包含main方法
        if (userCode.contains("public static void main")) {
            // 如果用户代码已包含main方法，直接返回用户代码，不进行拼接
            return userCode;
        }
        
        // 如果用户代码不包含main方法，则进行拼接
        String targetCharacter = "}";
        int targetLastIndex = userCode.lastIndexOf(targetCharacter);
        if (targetLastIndex != -1) {
            return userCode.substring(0, targetLastIndex) + "\n" + mainFunc + "\n" + userCode.substring(targetLastIndex);
        }
        throw new ServiceException(ResultCode.FAILED);
    }
}
