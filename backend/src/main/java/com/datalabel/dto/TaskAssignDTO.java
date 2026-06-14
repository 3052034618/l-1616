package com.datalabel.dto;

import lombok.Data;

import java.util.List;

@Data
public class TaskAssignDTO {

    private List<Long> taskIds;

    private Long annotatorId;
}
