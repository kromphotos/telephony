package com.kristina.ats.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kristina.ats.model.CallEvent;
import com.kristina.ats.service.HistoryService;

@RestController
public class HistoryController {
    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }
    
    @GetMapping("/history")
    public List<CallEvent> getHistory() {
        return historyService.getHistory();
    }
}
