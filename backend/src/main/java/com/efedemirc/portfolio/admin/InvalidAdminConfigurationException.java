package com.efedemirc.portfolio.admin;

import java.util.List;

/** The admin settings are missing or unusable. The message names variables, never their values. */
public class InvalidAdminConfigurationException extends RuntimeException {

    public InvalidAdminConfigurationException(List<String> problems) {
        super(String.join(System.lineSeparator(), problems));
    }
}
