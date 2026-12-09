package com.kristina.telephony.client.tree;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.FlowPanel;
import com.kristina.telephony.client.AppGwtService;
import com.kristina.telephony.client.events.AnswerCallEvent;
import com.kristina.telephony.client.events.AppEventBus;
import com.kristina.telephony.client.events.CallEndedEvent;
import com.kristina.telephony.client.events.CallEndedEventHandler;
import com.kristina.telephony.client.events.RefreshEvent;
import com.kristina.telephony.client.events.RefreshEventHandler;
import com.kristina.telephony.client.queue.QueuePresenter;
import com.kristina.telephony.client.queue.QueueView;
import com.kristina.telephony.shared.Apparatus;
import com.kristina.telephony.shared.Room;
import com.kristina.telephony.shared.TelephonyException;

public class TreePresenter implements CallEndedEventHandler, QueuePresenter.PhoneSelectionHandler, RefreshEventHandler {
    private static final String ERROR_UNKNOWN = "Произошла неизвестная ошибка!";
    private static final String ERROR_NO_SELECTION = "Пожалуйста выберите сначала аппарат и телефон!";

    private TreeInterface view;
    private QueueView queueView;

    private List<Room> currentRooms = new ArrayList<>();
    private Map<Long, List<TreeViewData>> roomsMap = new LinkedHashMap<>();
    private Map<Long, String> roomNamesMap = new LinkedHashMap<>();

    //то что нажато и то что мы будем проверять при нажатии на кнопку позвонить
    private Long selectedExtensionNumber;
    private String selectedPhone;//с очереди приходит через хэндлер

    public TreePresenter(final TreeInterface view) {
        this.view = view;

        queueView = new QueueView();
        new QueuePresenter(queueView, this);

        view.setHandler(new TreeInterface.TreeViewHandler() {
            @Override
            public void onApparatusSelected(Long extensionNumber) {
                selectedExtensionNumber = extensionNumber.equals(selectedExtensionNumber)
                        ? null
                        : extensionNumber;
                ;
                renderTree();
                updateAnswerButtonState();
            }

            @Override
            public void onAnswerClicked() {
                answerCall();
            }
        });

        AppEventBus.get().addHandler(CallEndedEvent.TYPE, this);
        AppEventBus.get().addHandler(RefreshEvent.TYPE, this);

        loadRooms();//загрузка комнат при старте
    }

    public void go(FlowPanel roomsColumn, FlowPanel callsColumn) {
        roomsColumn.add((com.google.gwt.user.client.ui.Widget) view);
        callsColumn.add(queueView);
    }

    private void loadRooms() {
        AppGwtService.get().getRooms(new AsyncCallback<List<Room>>() {
            @Override
            public void onSuccess(List<Room> rooms) {
                currentRooms = rooms;
                loadApparatuses();//после загрузки комнаты грузим аппараты для каждой
            }

            @Override
            public void onFailure(Throwable e) {
                if (e instanceof TelephonyException) {
                    view.showError(e.getMessage());
                } else {
                    Window.alert(ERROR_UNKNOWN);
                }
            }
        });
    }

    private void loadApparatuses() {
        roomsMap.clear();//очистка всех пар
        roomNamesMap.clear();

        if (currentRooms == null || currentRooms.isEmpty()) {
            selectedExtensionNumber = null;
            renderTree();
            updateAnswerButtonState();
            return;
        }

        final int totalRooms = currentRooms.size();
        final int[] loadedCount = { 0 };//массив из 1 элемента чтобы работать с анонимными классами и иметь возможность менять переменную

        for (final Room room : currentRooms) {
            roomNamesMap.put(room.getId(), room.getName());
            roomsMap.put(room.getId(), new ArrayList<TreeViewData>());

            AppGwtService.get().getApparatusInRoom(room.getId(), new AsyncCallback<List<Apparatus>>() {
                @Override
                public void onSuccess(List<Apparatus> apparatuses) {
                    List<TreeViewData> treeDataList = new ArrayList<>();
                    for (Apparatus app : apparatuses) {
                        treeDataList.add(new TreeViewData(
                                app.getExtensionNumber(),
                                app.getOperatorName(),
                                app.isBusy(),
                                app.getPhoneNumber()));
                    }
                    roomsMap.put(room.getId(), treeDataList);

                    loadedCount[0]++;
                    if (loadedCount[0] == totalRooms) {
                        clearUnavailableApparatusSelection();
                        renderTree();
                        updateAnswerButtonState();
                    }
                }

                @Override
                public void onFailure(Throwable e) {
                    if (e instanceof TelephonyException) {
                        view.showError(e.getMessage());
                    } else {
                        Window.alert(ERROR_UNKNOWN);
                    }
                }
            });
        }
    }

    private void clearUnavailableApparatusSelection() {
        if (selectedExtensionNumber == null) {
            return;
        }

        for (List<TreeViewData> apparatuses : roomsMap.values()) {
            for (TreeViewData apparatus : apparatuses) {
                if (selectedExtensionNumber.equals(apparatus.getExtensionNumber())
                        && !apparatus.isBusy()) {
                    return;
                }
            }
        }

        selectedExtensionNumber = null;
    }

    private void renderTree() {
        view.showTree(roomsMap, roomNamesMap, selectedExtensionNumber);
    }

    private void updateAnswerButtonState() {
        view.setAnswerButtonEnabled((selectedExtensionNumber != null && selectedPhone != null));
    }

    private void answerCall() {
        if (selectedExtensionNumber == null || selectedPhone == null) {
            view.showError(ERROR_NO_SELECTION);
            return;
        }

        AppGwtService.get().answerCall(selectedExtensionNumber, selectedPhone, new AsyncCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                //сброс выбора
                selectedExtensionNumber = null;
                selectedPhone = null;
                updateAnswerButtonState();

                //перезагружаем очередь и дерево и активные звонки
                loadRooms();

                AppEventBus.get().fireEvent(new AnswerCallEvent());
            }

            @Override
            public void onFailure(Throwable e) {
                if (e instanceof TelephonyException) {
                    view.showError(e.getMessage());
                } else {
                    Window.alert(ERROR_UNKNOWN);
                }
            }
        });
    }

    @Override
    public void onPhoneSelected(String phoneNumber) {
        selectedPhone = phoneNumber;
        updateAnswerButtonState();
    }

    @Override
    public void onCallEnded(CallEndedEvent event) {
        loadRooms();
    }

    @Override
    public void onRefresh(RefreshEvent event) {
        loadRooms();
    }
}
