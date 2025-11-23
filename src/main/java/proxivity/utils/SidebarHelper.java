package proxivity.utils;

import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

/**
 * Utility class that centralizes sidebar highlight logic so each view
 * can simply declare which nav item is active.
 */
public final class SidebarHelper {

    private static final String LOGOUT_BUTTON_ID = "logoutButton";

    private SidebarHelper() {
        // Utility class
    }

    public static void highlightActive(VBox sidebarRoot, SidebarItem activeItem) {
        if (sidebarRoot == null || activeItem == null) {
            return;
        }

        for (SidebarItem item : SidebarItem.values()) {
            clearActiveState(sidebarRoot, item);
        }

        applyActiveState(sidebarRoot, activeItem);
    }

    public static void bindNavigation(
            VBox sidebarRoot,
            Runnable dashboardHandler,
            Runnable profileHandler,
            Runnable caloriesHandler,
            Runnable activitiesHandler,
            Runnable targetHandler,
            Runnable reportsHandler,
            Runnable todoHandler,
            Runnable logoutHandler,
            Runnable chatbotHandler) {

        if (sidebarRoot == null) {
            return;
        }

        bindHandler(sidebarRoot, SidebarItem.DASHBOARD.buttonId, dashboardHandler);
        bindHandler(sidebarRoot, SidebarItem.PROFILE.buttonId, profileHandler);
        bindHandler(sidebarRoot, SidebarItem.CALORIES.buttonId, caloriesHandler);
        bindHandler(sidebarRoot, SidebarItem.ACTIVITIES.buttonId, activitiesHandler);
        bindHandler(sidebarRoot, SidebarItem.TARGET.buttonId, targetHandler);
        bindHandler(sidebarRoot, SidebarItem.REPORTS.buttonId, reportsHandler);
        bindHandler(sidebarRoot, SidebarItem.TODO.buttonId, todoHandler);
        bindHandler(sidebarRoot, SidebarItem.CHATBOT.buttonId, chatbotHandler); // NEW - Bind chatbot handler
        bindHandler(sidebarRoot, LOGOUT_BUTTON_ID, logoutHandler);
    }

    private static void bindHandler(Parent root, String nodeId, Runnable handler) {
        Node node = root.lookup("#" + nodeId);
        if (node == null) {
            return;
        }
        if (handler == null) {
            node.setOnMouseClicked(null);
        } else {
            node.setOnMouseClicked(event -> handler.run());
        }
    }

    private static void clearActiveState(Parent sidebarRoot, SidebarItem item) {
        Node buttonNode = sidebarRoot.lookup("#" + item.buttonId);
        if (buttonNode instanceof Pane pane) {
            pane.getStyleClass().remove("nav-button-active");
            pane.lookupAll(".nav-icon").forEach(icon -> icon.getStyleClass().remove("nav-icon-fill-active"));
        }

        Node labelNode = sidebarRoot.lookup("#" + item.labelId);
        if (labelNode instanceof Label label) {
            ObservableList<String> classes = label.getStyleClass();
            classes.remove("nav-text-active");
            if (!classes.contains("nav-text")) {
                classes.add("nav-text");
            }
        }
    }

    private static void applyActiveState(Parent sidebarRoot, SidebarItem item) {
        Node buttonNode = sidebarRoot.lookup("#" + item.buttonId);
        if (buttonNode instanceof Pane pane) {
            ObservableList<String> classes = pane.getStyleClass();
            if (!classes.contains("nav-button-active")) {
                classes.add("nav-button-active");
            }
            pane.lookupAll(".nav-icon").forEach(icon -> {
                ObservableList<String> iconClasses = icon.getStyleClass();
                if (!iconClasses.contains("nav-icon-fill-active")) {
                    iconClasses.add("nav-icon-fill-active");
                }
            });
        }

        Node labelNode = sidebarRoot.lookup("#" + item.labelId);
        if (labelNode instanceof Label label) {
            ObservableList<String> classes = label.getStyleClass();
            classes.remove("nav-text");
            if (!classes.contains("nav-text-active")) {
                classes.add("nav-text-active");
            }
        }
    }

    public enum SidebarItem {
        DASHBOARD("dashboardNavButton", "dashboardNavLabel"),
        PROFILE("profileNavButton", "profileNavLabel"),
        CALORIES("caloriesNavButton", "caloriesNavLabel"),
        ACTIVITIES("activitiesNavButton", "activitiesNavLabel"),
        TARGET("targetNavButton", "targetNavLabel"),
        REPORTS("reportsNavButton", "reportsNavLabel"),
        TODO("todoNavButton", "todoNavLabel"),
        CHATBOT("chatbotNavButton", "chatbotNavLabel");

        private final String buttonId;
        private final String labelId;

        SidebarItem(String buttonId, String labelId) {
            this.buttonId = buttonId;
            this.labelId = labelId;
        }
    }
}
