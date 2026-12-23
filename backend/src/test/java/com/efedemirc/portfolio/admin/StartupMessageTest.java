package com.efedemirc.portfolio.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;

@ExtendWith(OutputCaptureExtension.class)
class StartupMessageTest {

    @Test
    void missingSettingsStopTheStartupWithAShortExplanation(CapturedOutput output) {
        var application = new SpringApplicationBuilder(OnlyTheCredentials.class).web(WebApplicationType.NONE);

        assertThatThrownBy(() -> application.run("--admin.username=", "--admin.password-hash=", "--admin.jwt-secret="))
                .hasRootCauseInstanceOf(InvalidAdminConfigurationException.class);
        assertThat(output).contains("APPLICATION FAILED TO START", "ADMIN_USERNAME is missing", "README");
    }

    @EnableConfigurationProperties(AdminProperties.class)
    @Import(AdminCredentials.class)
    static class OnlyTheCredentials {
    }
}
