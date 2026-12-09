package com.kristina.telephony.client.activecalls;

import java.util.List;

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

public class ActiveCallsView extends Composite implements ActiveCallsInterface {
    private static final String ACTIVE_CALLS_HEADER = "Текущие звонки:";
    private static final String EMPTY_STRING = " ";
    private static final String NO_ACTIVE_CALLS_ERROR = "Нет активных звонков!";
    private static final String END_CALL_BUTTON = "Окончить";

    private ActiveCallsViewHandler handler;

    private VerticalPanel callsPanel;
    private Label errorLabel;
    private Button endButton;

    public ActiveCallsView() {
        VerticalPanel mainPanel = new VerticalPanel();
        mainPanel.setWidth("100%");

        callsPanel = new VerticalPanel();
        ScrollPanel scrollPanel = new ScrollPanel(callsPanel);
        scrollPanel.setWidth("100%");
        scrollPanel.setHeight("165px");
        scrollPanel.getElement().getStyle().setProperty("boxSizing", "border-box");
        scrollPanel.getElement().getStyle().setProperty("border", "1px solid #8797a6");
        scrollPanel.getElement().getStyle().setPadding(6, Unit.PX);
        scrollPanel.getElement().getStyle().setBackgroundColor("#edf0f3");

        errorLabel = new Label();
        errorLabel.getElement().getStyle().setColor("red");

        endButton = new Button(END_CALL_BUTTON);
        endButton.setEnabled(false);
        endButton.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                if (handler != null) {
                    handler.onEndCall();
                }
            }
        });

        Label activeCallsHeader = new Label(ACTIVE_CALLS_HEADER);
        activeCallsHeader.getElement().getStyle().setFontWeight(FontWeight.BOLD);

        endButton.getElement().getStyle().setProperty("background", "#c9e4f8");
        endButton.getElement().getStyle().setProperty("border", "1px solid #7ba4c4");
        endButton.getElement().getStyle().setProperty("borderRadius", "4px");

        FlowPanel header = new FlowPanel();
        header.getElement().getStyle().setProperty("display", "flex");
        header.getElement().getStyle().setProperty("alignItems", "center");
        header.getElement().getStyle().setProperty("justifyContent", "space-between");
        header.getElement().getStyle().setMarginBottom(6, Unit.PX);

        header.add(activeCallsHeader);
        header.add(endButton);

        mainPanel.add(header);
        mainPanel.add(scrollPanel);
        mainPanel.add(errorLabel);
        initWidget(mainPanel);
    }

    @Override
    public void showActiveCalls(List<ActiveCallsViewData> calls, Long selectedExtensionNumber) {
        callsPanel.clear();
        errorLabel.setText(EMPTY_STRING);
        endButton.setEnabled(false);

        if (calls == null || calls.isEmpty()) {
            Label emptyLabel = new Label(NO_ACTIVE_CALLS_ERROR);
            emptyLabel.getElement().getStyle().setPaddingLeft(15, Unit.PX);
            emptyLabel.getElement().getStyle().setColor("#888888");
            callsPanel.add(emptyLabel);
            return;
        }

        for (final ActiveCallsViewData data : calls) {
            String text = data.getExtensionNumber() + EMPTY_STRING + data.getOperatorName() + EMPTY_STRING + data.getPhoneNumber();
            final Label callLabel = new Label(text);

            callLabel.getElement().getStyle().setCursor(Cursor.POINTER);
            callLabel.getElement().getStyle().setPadding(4, Unit.PX);
            callLabel.getElement().getStyle().setProperty("borderBottom", "1px solid #eeeeee");

            if (data.getExtensionNumber().equals(selectedExtensionNumber)) {
                callLabel.getElement().getStyle().setBackgroundColor("#b3d4fc");
                callLabel.getElement().getStyle().setFontWeight(FontWeight.BOLD);
                endButton.setEnabled(true);
            }

            callLabel.addClickHandler(new ClickHandler() {
                @Override
                public void onClick(ClickEvent event) {
                    if (handler != null) {
                        handler.onActiveCallSelected(data.getExtensionNumber());
                    }
                }
            });
            callsPanel.add(callLabel);
        }
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
    }

    @Override
    public void setHandler(ActiveCallsViewHandler handler) {
        this.handler = handler;
    }
}
