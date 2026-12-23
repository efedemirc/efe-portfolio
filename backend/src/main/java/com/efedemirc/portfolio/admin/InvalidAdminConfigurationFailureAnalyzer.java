package com.efedemirc.portfolio.admin;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

/** Turns the exception into a short startup message instead of a long stack trace. */
public class InvalidAdminConfigurationFailureAnalyzer
        extends AbstractFailureAnalyzer<InvalidAdminConfigurationException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, InvalidAdminConfigurationException cause) {
        return new FailureAnalysis(
                "The admin login is not configured correctly:" + System.lineSeparator() + cause.getMessage(),
                "Set the variables in the .env file or in the environment. The README explains how to create them.",
                cause);
    }
}
