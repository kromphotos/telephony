package com.kristina.telephony.client;

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.dom.client.Style.Unit;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.Window.ClosingEvent;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.RootPanel;
import com.kristina.telephony.client.activecalls.ActiveCallsPresenter;
import com.kristina.telephony.client.activecalls.ActiveCallsView;
import com.kristina.telephony.client.events.AppEventBus;
import com.kristina.telephony.client.events.RefreshEvent;
import com.kristina.telephony.client.tree.TreePresenter;
import com.kristina.telephony.client.tree.TreeView;

public class TelephonyEntryPoint implements EntryPoint {
    private static final int REFRESH_INTERVAL_MS = 5000;

    public void onModuleLoad() {
        TreeView treeView = new TreeView();
        TreePresenter treePresenter = new TreePresenter(treeView);

        ActiveCallsView activeCallsView = new ActiveCallsView();
        new ActiveCallsPresenter(activeCallsView);

        FlowPanel mainPanel = new FlowPanel();
        
        FlowPanel leftColumn = new FlowPanel();
        FlowPanel rightColumn = new FlowPanel();
        
        mainPanel.getElement().getStyle().setProperty("display", "grid");
        mainPanel.getElement().getStyle()
        .setProperty("gridTemplateColumns", "220px minmax(0, 1fr)");
        mainPanel.getElement().getStyle().setProperty("alignItems", "start");
        mainPanel.getElement().getStyle().setProperty("gap", "24px");
        mainPanel.getElement().getStyle().setProperty("maxWidth", "760px");
        mainPanel.getElement().getStyle().setMargin(16, Unit.PX);
        
        rightColumn.getElement().getStyle().setProperty("display", "grid");
        rightColumn.getElement().getStyle().setProperty("gap", "16px");

        treePresenter.go(leftColumn, rightColumn);

        rightColumn.add(activeCallsView);

        mainPanel.add(leftColumn);
        mainPanel.add(rightColumn);

        RootPanel.get().add(mainPanel);

        final Timer refreshTimer = new Timer() {
            @Override
            //что будет выполняться через заданное кол-во секунд???
            public void run() {
                AppEventBus.get().fireEvent(new RefreshEvent());
            }
        };
        refreshTimer.scheduleRepeating(REFRESH_INTERVAL_MS);

        Window.addWindowClosingHandler(new Window.ClosingHandler() {
            @Override
            public void onWindowClosing(ClosingEvent event) {
                refreshTimer.cancel();
            }
        });
    }
}
