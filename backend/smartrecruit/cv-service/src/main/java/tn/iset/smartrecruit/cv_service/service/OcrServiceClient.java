package tn.iset.smartrecruit.cv_service.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tn.iset.smartrecruit.cv_service.dto.OcrResponse;

import java.io.IOException;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Duration;
import org.springframework.core.io.FileSystemResource;

@Component
public class OcrServiceClient {

    private final RestClient rest;

    public OcrServiceClient(@Value("${app.ocr-url}") String ocrUrl) {
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(Duration.ofMinutes(5));
        this.rest = RestClient.builder().baseUrl(ocrUrl).requestFactory(factory).build();
    }

    @CircuitBreaker(name = "ocrService", fallbackMethod = "ocrUnavailable")
    public OcrResponse analyze(Path pdf) {
        var body = new LinkedMultiValueMap<String, Object>();
        body.add("file", new FileSystemResource(pdf));
        return rest.post().uri("/analyse")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(OcrResponse.class);
    }

    private OcrResponse ocrUnavailable(Path pdf, Throwable failure) {
        if (failure instanceof HttpClientErrorException clientError) {
            throw clientError;
        }
        throw new ResourceAccessException(
                "OCR service is temporarily unavailable",
                new IOException("OCR request failed", failure));
    }
}
