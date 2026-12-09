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
import com.google.gwt.user.client.ui.FlowPanel;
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
        mainPanel.setWidth("100%");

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
        scrollPanel.setWidth("100%"); // Список занимает всю ширину блока комнат.
        scrollPanel.setHeight("390px"); // Высота видимой области дерева.
        scrollPanel.getElement().getStyle().setProperty("boxSizing", "border-box"); // Рамка и отступ входят в размер.
        scrollPanel.getElement().getStyle().setProperty("border", "1px solid #8797a6"); // Рамка толщиной 1 px.
        scrollPanel.getElement().getStyle().setPadding(6, Unit.PX); // Отступ от рамки до содержимого.
        scrollPanel.getElement().getStyle().setBackgroundColor("#edf0f3"); // Светло-серый фон.

        errorLabel = new Label();
        errorLabel.getElement().getStyle().setColor("red");

        Label roomsHeader = new Label(LABEL_ROOMS);
        roomsHeader.getElement().getStyle().setFontWeight(FontWeight.BOLD);

        answerButton.getElement().getStyle().setProperty("background", "#c9e4f8");
        answerButton.getElement().getStyle().setProperty("border", "1px solid #7ba4c4");
        answerButton.getElement().getStyle().setProperty("borderRadius", "4px");

        FlowPanel header = new FlowPanel();
        // Ставим заголовок и кнопку в одну строку.
        header.getElement().getStyle().setProperty("display", "flex");
        // Выравниваем их по центру по высоте.
        header.getElement().getStyle().setProperty("alignItems", "center");
        // Разводим заголовок и кнопку к противоположным краям.
        header.getElement().getStyle().setProperty("justifyContent", "space-between");
        // Оставляем 6 px между этой строкой и рамкой списка.
        header.getElement().getStyle().setMarginBottom(6, Unit.PX);

        header.add(roomsHeader);
        header.add(answerButton);

        mainPanel.add(header);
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
