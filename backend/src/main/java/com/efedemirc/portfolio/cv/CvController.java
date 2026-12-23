package com.efedemirc.portfolio.cv;

import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CvController {

    private final CvService service;

    CvController(CvService service) {
        this.service = service;
    }

    @GetMapping("/api/cv.pdf")
    public ResponseEntity<byte[]> downloadCv() {
        CvFile cv = service.getCv();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(cv.name()).build().toString())
                .cacheControl(CacheControl.noCache()) // an old CV must not come from the browser cache
                .body(cv.pdf());
    }
}
