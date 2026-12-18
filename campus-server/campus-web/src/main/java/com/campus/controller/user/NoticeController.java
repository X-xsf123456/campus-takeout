package com.campus.controller.user;

import com.campus.entity.Notice;
import com.campus.result.Result;
import com.campus.service.NoticeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C端公告
 */
@RestController("userNoticeController")
@RequestMapping("/user/notice")
@Api(tags = "C端-公告接口")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    @ApiOperation("公告列表")
    public Result<List<Notice>> list() {
        return Result.success(noticeService.list());
    }
}
