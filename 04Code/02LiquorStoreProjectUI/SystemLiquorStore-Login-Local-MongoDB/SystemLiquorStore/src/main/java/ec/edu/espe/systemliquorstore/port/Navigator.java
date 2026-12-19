package ec.edu.espe.systemliquorstore.port;

import ec.edu.espe.systemliquorstore.controller.ReportExportAction;
import ec.edu.espe.systemliquorstore.service.ApplicationServices;

public interface Navigator {
    Dialogs dialogs();

    void show(Screen current, Destination destination, ApplicationServices services, ReportExportAction export);

    default void show(Screen current, Destination destination, ApplicationServices services) {
        show(current, destination, services, null);
    }
}
