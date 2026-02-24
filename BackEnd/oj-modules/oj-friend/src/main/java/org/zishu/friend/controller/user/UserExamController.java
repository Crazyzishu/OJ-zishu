package org.zishu.friend.controller.user;

import org.zishu.common.core.constants.HttpConstants;
import org.zishu.common.core.controller.BaseController;
import org.zishu.common.core.domain.R;
import org.zishu.common.core.domain.TableDataInfo;
import org.zishu.friend.aspect.CheckUserStatus;
import org.zishu.friend.domain.exam.dto.ExamDTO;
import org.zishu.friend.domain.exam.dto.ExamQueryDTO;
import org.zishu.friend.service.user.IUserExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/exam")
public class UserExamController extends BaseController {

    @Autowired
    private IUserExamService userExamService;

    @CheckUserStatus
    @PostMapping("/enter")
    public R<Void> enter(@RequestHeader(HttpConstants.AUTHENTICATION) String token, @RequestBody ExamDTO examDTO) {
        return toR(userExamService.enter(token, examDTO.getExamId()));
    }

    @GetMapping("/list")
    public TableDataInfo list(ExamQueryDTO examQueryDTO) {
        return userExamService.list(examQueryDTO);
    }
}
