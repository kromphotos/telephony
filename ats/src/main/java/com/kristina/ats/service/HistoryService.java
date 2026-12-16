package com.kristina.ats.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.kristina.ats.model.CallEvent;

@Service
public class HistoryService {
    private final List<CallEvent> events = new ArrayList<>();
    
    public synchronized void addEvent(CallEvent event) {
        events.add(event);
    }
    
    public synchronized List<CallEvent> getHistory() {
        List<CallEvent> history = new ArrayList<>(events);
        history.sort(Comparator.comparing(CallEvent::getTime));
        return history;
    }
}
