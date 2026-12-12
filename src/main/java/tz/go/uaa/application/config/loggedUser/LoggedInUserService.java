package tz.go.uaa.application.config.loggedUser;


import tz.go.uaa.application.entity.OAuth2RegisteredClient;
import tz.go.uaa.application.entity.UserAccount;

import java.util.List;

public interface LoggedInUserService {

    LoggedUserDetails getLoggedInUser();

    UserAccount getUserAccount();

    boolean hasAnyPermission(List<String> permissions);

    boolean hasAnyPermission(String permission);

    boolean isClientLoggedIn();

    OAuth2RegisteredClient getLoggedInOAuth2Client();
}
