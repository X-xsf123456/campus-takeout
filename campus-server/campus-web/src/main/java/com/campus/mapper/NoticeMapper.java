package com.campus.mapper;

import com.campus.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NoticeMapper {

    @Select("select * from notice where status = 1 order by create_time desc limit 10")
    List<Notice> listVisible();
}
