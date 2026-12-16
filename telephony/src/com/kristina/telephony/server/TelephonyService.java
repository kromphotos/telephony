package com.kristina.telephony.server;

import java.util.List;

import com.kristina.telephony.shared.ActiveCall;
import com.kristina.telephony.shared.Apparatus;
import com.kristina.telephony.shared.Room;
import com.kristina.telephony.shared.TelephonyException;

public interface TelephonyService {
    List<String> getQueue() throws TelephonyException;

    void answerCall(Long extensionNumber, String phoneNumber) throws TelephonyException;

    void endCall(Long extensionNumber) throws TelephonyException;

    List<ActiveCall> getActiveCalls() throws TelephonyException;

    List<Room> getRooms() throws TelephonyException;

    List<Apparatus> getApparatusInRoom(Long roomId) throws TelephonyException;
}
