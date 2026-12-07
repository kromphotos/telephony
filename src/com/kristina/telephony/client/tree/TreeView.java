package com.kristina.telephony.client.tree;

import java.util.List;
import java.util.Map;

import com.google.gwt.dom.client.Style.Cursor;
import com.google.gwt.dom.client.Style.FontWeight;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ScrollPanel;
import com.google.gwt.user.client.ui.VerticalPanel;

public class TreeView extends Composite implements TreeInterface {
    private static final String LABEL_ROOMS = "Комнаты:";
    private static final String NO_AVALIABLE_APPARATUS = "Нет свободных операторов!";
    private static final String EMPTY_STRING = " ";
    private static final String ISBUSY_TEXT = "(занят: ";
    private static final String ROOM_IS_EMPTY_ERROR = "Комната - пустая!";
    private static final String ANSWER_BUTTON = "Ответить";

    private TreeViewHandler handler;

    private VerticalPanel treePanel;
    private Button answerButton;
    private Label errorLabel;

    public TreeView() {
        VerticalPanel mainPanel = new VerticalPanel();

        answerButton = new Button(ANSWER_BUTTON);
        answerButton.setEnabled(false);
        answerButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                if (handler != null) {
                    handler.onAnswerClicked();
                }
            }
        });

        treePanel = new VerticalPanel();
        ScrollPanel scrollPanel = new ScrollPanel(treePanel);
        scrollPanel.setHeight("400px");

        errorLabel = new Label();
        errorLabel.getElement().getStyle().setColor("red");

        Label roomsHeader = new Label(LABEL_ROOMS);
        roomsHeader.getElement().getStyle().setFontWeight(FontWeight.BOLD);
        roomsHeader.getElement().getStyle().setMarginTop(8, Unit.PX);
        roomsHeader.getElement().getStyle().setMarginBottom(6, Unit.PX);

        mainPanel.add(answerButton);
        mainPanel.add(roomsHeader);
        mainPanel.add(scrollPanel);
        mainPanel.add(errorLabel);

        initWidget(mainPanel);
    }

    @Override
    public void showTree(Map<Long, List<TreeViewData>> rooms, Map<Long, String> roomNames, Long selectedExtensionNumber) {
        treePanel.clear();
        errorLabel.setText(EMPTY_STRING);

        if (rooms == null || rooms.isEmpty()) {
            treePanel.add(new Label(ROOM_IS_EMPTY_ERROR));
            return;
        }

        for (Map.Entry<Long, List<TreeViewData>> entry : rooms.entrySet()) {
            Long roomId = entry.getKey();
            List<TreeViewData> apparatuses = entry.getValue();

            String roomName = roomNames.get(roomId);

            Label roomLabel = new Label(roomName + ":");
            roomLabel.getElement().getStyle().setFontWeight(FontWeight.BOLD);
            roomLabel.getElement().getStyle().setPaddingTop(8, Unit.PX);
            roomLabel.getElement().getStyle().setPaddingBottom(4, Unit.PX);
            treePanel.add(roomLabel);

            //список аппаратов у комнаты
            if (apparatuses != null && !apparatuses.isEmpty()) {
                for (final TreeViewData app : apparatuses) {
                    String text = app.getExtensionNumber() + EMPTY_STRING + app.getOperatorName();

                    if (app.isBusy() && app.getPhoneNumber() != null) {
                        text += ISBUSY_TEXT + app.getPhoneNumber() + ")";
                    }

                    final Label appLabel = new Label(text);

                    appLabel.getElement().getStyle().setPaddingTop(4, Unit.PX);
                    appLabel.getElement().getStyle().setPaddingRight(4, Unit.PX);
                    appLabel.getElement().getStyle().setPaddingBottom(4, Unit.PX);
                    appLabel.getElement().getStyle().setPaddingLeft(15, Unit.PX);
                    appLabel.getElement().getStyle()
                            .setProperty("borderBottom", "1px solid #eeeeee");

                    if (app.isBusy()) {
                        appLabel.getElement().getStyle().setColor("#666666");
                        appLabel.getElement().getStyle().setBackgroundColor("#f2f2f2");
                        appLabel.getElement().getStyle().setCursor(Cursor.DEFAULT);

                    } else {
                        appLabel.getElement().getStyle().setCursor(Cursor.POINTER);

                        if (app.getExtensionNumber().equals(selectedExtensionNumber)) {
                            appLabel.getElement().getStyle().setBackgroundColor("#b3d4fc");
                            appLabel.getElement().getStyle().setFontWeight(FontWeight.BOLD);
                        }

                        appLabel.addClickHandler(new ClickHandler() {
                            @Override
                            public void onClick(ClickEvent event) {
                                if (handler != null) {
                                    handler.onApparatusSelected(app.getExtensionNumber());
                                }
                            }
                        });
                    }

                    treePanel.add(appLabel);
                }
            } else {
                Label emptyLabel = new Label(NO_AVALIABLE_APPARATUS);
                emptyLabel.getElement().getStyle().setPaddingLeft(15, Unit.PX);
                emptyLabel.getElement().getStyle().setColor("#888888");
                treePanel.add(emptyLabel);
            }
        }

    }

    @Override
    public void setAnswerButtonEnabled(boolean enabled) {
        answerButton.setEnabled(enabled);
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
    }

    @Override
    public void setHandler(TreeViewHandler handler) {
        this.handler = handler;
    }
}
