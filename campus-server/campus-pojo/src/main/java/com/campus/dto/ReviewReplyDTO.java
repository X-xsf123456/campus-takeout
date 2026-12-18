package com.campus.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ReviewReplyDTO implements Serializable {

    private Long id;

    private String reply;

    private List<String> images;
}
