package com.efedemirc.portfolio.cv;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.profile.ProfileResponse;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class CvServiceTest {

    private final AtomicInteger renderings = new AtomicInteger();
    private final CvService service = new CvService(null, null, null, null, null, null, new CvRenderer() {
        @Override
        byte[] render(CvContent content) {
            renderings.incrementAndGet();
            return new byte[0];
        }
    });

    @Test
    void rendersOnlyWhenTheContentChanges() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Callable<CvFile> download = () -> service.getCv(content("Same Name"));
            executor.invokeAll(IntStream.range(0, 50).mapToObj(i -> download).toList());
        }
        assertThat(renderings).hasValue(1);

        assertThat(service.getCv(content("New Name")).name()).isEqualTo("New_Name_CV.pdf");
        assertThat(renderings).hasValue(2);
    }

    @Test
    void theFileNameHasOnlyPlainLetters() {
        assertThat(CvService.fileName("Şule Işık-Öğüç")).isEqualTo("Sule_Isik_Oguc_CV.pdf");
    }

    private static CvContent content(String name) {
        return new CvContent(new ProfileResponse(name, "", "", null, null, null, null),
                List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
