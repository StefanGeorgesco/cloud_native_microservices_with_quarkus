package fr.stefangeorgesco.smartbar.orderclient.login;

import fr.stefangeorgesco.smartbar.backoffice.api.model.ApiMenu;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class MenuApiClientImpl implements MenuApiClient {

    private final String apiUrl;

    public MenuApiClientImpl(@ConfigProperty(name = "backoffice.menuapi.url") String apiUrl) {
        this.apiUrl = apiUrl;
    }

    @Override
    public ApiMenu getMenu() {
        // TO DO: Implement the logic to call the backoffice menu API and retrieve the menu data.
        return new ApiMenu();
    }
}
