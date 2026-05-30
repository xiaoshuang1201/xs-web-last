package com.xdinglu.rag;

import lombok.Data;

@Data
public class FaqEntry {
    private int id;
    private String question;
    private String answer;
    private String category;
    private String keywords;
}
