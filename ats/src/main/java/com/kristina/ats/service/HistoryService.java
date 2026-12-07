package com.kristina.ats.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.kristina.ats.model.CallEvent;

@Service
public class HistoryService {
    private final List<CallEvent> events = new ArrayList<>();
    
    //добавление события в историю
    public synchronized void addEvent(CallEvent event) {
        events.add(event);
    }
    
    //браузер получает весь накопленный список, отсортированный по времени
    public synchronized List<CallEvent> getHistory() {
        List<CallEvent> history = new ArrayList<>(events);
        history.sort(Comparator.comparing(CallEvent::getTime));
        return history;
    }
}
