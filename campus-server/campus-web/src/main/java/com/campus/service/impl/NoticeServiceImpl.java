package com.campus.service.impl;

import com.campus.entity.Notice;
import com.campus.mapper.NoticeMapper;
import com.campus.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public List<Notice> list() {
        return noticeMapper.listVisible();
    }
}
