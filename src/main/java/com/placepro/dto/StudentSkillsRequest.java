package com.placepro.dto;

import lombok.Data;

import java.util.List;

@Data
public class StudentSkillsRequest {
    private List<String> skillNames;
}