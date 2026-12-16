package com.kristina.telephony.server;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.kristina.telephony.server.model.IncomingCall;
import com.kristina.telephony.server.rabbitmq.EventPublisher;
import com.kristina.telephony.shared.ActiveCall;
import com.kristina.telephony.shared.Apparatus;
import com.kristina.telephony.shared.TelephonyException;

public class CallService {
    private static final Logger LOGGER = Logger.getLogger(CallService.class.getName());

    private final EventPublisher eventPublisher = new EventPublisher();
    private final Map<String, IncomingCall> incomingCalls = new ConcurrentHashMap<>();
    private final Map<Long, ActiveCall> activeCalls = new ConcurrentHashMap<>();
    private final Map<Long, String> busyApparatus = new ConcurrentHashMap<>();

    private static final CallService INSTANCE = new CallService();

    public static CallService getInstance() {
        return INSTANCE;
    }

    private CallService() {
    }

    public synchronized void addIncomingCall(String phoneNumber) throws TelephonyException {
        if (incomingCalls.containsKey(phoneNumber)) {
            throw new TelephonyException("Call is already in queue!");
        }
        IncomingCall call = new IncomingCall(phoneNumber, new Date());
        incomingCalls.put(phoneNumber, call);

        try {
            eventPublisher.publishIncoming(phoneNumber, call.getCreatedTime());
        } catch (IOException e) {
            LOGGER.warning("Error publishing INCOMING event: " + e.getMessage());
        }
    }

    public synchronized void cancelIncomingCall(String phoneNumber) throws TelephonyException {
        IncomingCall removedCall = incomingCalls.remove(phoneNumber);

        if (removedCall == null) {
            throw new TelephonyException("Call not in queue!");
        }

        try {
            eventPublisher.publishCancelled(phoneNumber, new Date());
        } catch (IOException e) {
            LOGGER.warning("Error publishing CANCELLED event: " + e.getMessage());
        }
    }

    public List<String> getQueue() throws TelephonyException {
        return incomingCalls.values().stream()
                .sorted(Comparator.comparing(IncomingCall::getCreatedTime))
                .map(IncomingCall::getPhoneNumber)
                .collect(Collectors.toList());
    }

    public synchronized void answerCall(Long extensionNumber, String phoneNumber, Apparatus apparatus) throws TelephonyException {
        if (busyApparatus.containsKey(extensionNumber)) {
            throw new TelephonyException("Apparatus is busy");
        }

        IncomingCall incomingCall = incomingCalls.remove(phoneNumber);
        if (incomingCall == null) {
            throw new TelephonyException("Call not found in queue");
        }

        ActiveCall activeCall = new ActiveCall();
        activeCall.setExtensionNumber(extensionNumber);
        activeCall.setOperatorName(apparatus.getOperatorName());
        activeCall.setPhoneNumber(phoneNumber);
        activeCall.setStartedAt(new Date());

        activeCalls.put(extensionNumber, activeCall);
        busyApparatus.put(extensionNumber, phoneNumber);

        try {
            eventPublisher.publishAnswered(
                    phoneNumber,
                    extensionNumber,
                    apparatus.getOperatorName(),
                    activeCall.getStartedAt());
        } catch (IOException e) {
            LOGGER.warning("Error publishing ANSWERED event: " + e.getMessage());
        }
    }

    public synchronized void endCall(Long extensionNumber) throws TelephonyException {
        ActiveCall activeCall = activeCalls.get(extensionNumber);

        if (activeCall == null) {
            throw new TelephonyException("Apparatus is free!");
        }

        String phoneNumber = activeCall.getPhoneNumber();
        String operatorName = activeCall.getOperatorName();
        Date endedAt = new Date();

        activeCalls.remove(extensionNumber);
        busyApparatus.remove(extensionNumber);

        try {
            eventPublisher.publishEnded(phoneNumber, extensionNumber, operatorName, endedAt);
        } catch (IOException e) {
            LOGGER.warning("Error publishing ENDED event: " + e.getMessage());
        }
    }

    public List<ActiveCall> getActiveCalls() throws TelephonyException {
        return new ArrayList<>(activeCalls.values());
    }

    public String getPhoneNumberByExtension(Long extensionNumber) {
        return busyApparatus.get(extensionNumber);
    }
}
