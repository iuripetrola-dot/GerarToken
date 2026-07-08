package br.com.exemplo.ssotoken.service;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.exemplo.ssotoken.config.SsoProperties;
import br.com.exemplo.ssotoken.dto.SsoTokenResponse;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class SsoTokenService {

    private final RestTemplate restTemplate;
    private final SsoProperties ssoProperties;
    private final ObjectMapper objectMapper;

    public SsoTokenService(RestTemplate restTemplate, SsoProperties ssoProperties, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.ssoProperties = ssoProperties;
        this.objectMapper = objectMapper;
    }

    public SsoTokenResponse gerarToken() {
        HttpHeaders headers = createHeaders();
        HttpEntity<?> entity = createRequestEntity(headers);

        ResponseEntity<String> response = restTemplate.exchange(
            ssoProperties.getUrl(),
            HttpMethod.resolve(ssoProperties.getMethod().toUpperCase()),
            entity,
            String.class
        );

        Map<String, Object> responseBody = parseResponse(response.getBody());
        Object tokenValue = responseBody.get(ssoProperties.getTokenField());

        return new SsoTokenResponse(
            tokenValue != null ? String.valueOf(tokenValue) : null,
            response.getStatusCodeValue(),
            responseBody,
            response.getBody()
        );
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        MediaType mediaType = MediaType.parseMediaType(ssoProperties.getContentType());
        headers.setContentType(mediaType);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        for (Map.Entry<String, String> entry : ssoProperties.getHeaders().entrySet()) {
            headers.set(entry.getKey(), entry.getValue());
        }

        if (ssoProperties.isBasicAuthEnabled()
            && StringUtils.hasText(ssoProperties.getClientId())
            && StringUtils.hasText(ssoProperties.getClientSecret())) {
            headers.setBasicAuth(
                ssoProperties.getClientId(),
                ssoProperties.getClientSecret(),
                StandardCharsets.UTF_8
            );
        }

        return headers;
    }

    private HttpEntity<?> createRequestEntity(HttpHeaders headers) {
        if (MediaType.APPLICATION_FORM_URLENCODED.includes(MediaType.parseMediaType(ssoProperties.getContentType()))) {
            return new HttpEntity<MultiValueMap<String, String>>(createFormBody(), headers);
        }

        return new HttpEntity<Map<String, String>>(createJsonBody(), headers);
    }

    private MultiValueMap<String, String> createFormBody() {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<String, String>();
        addDefaultBodyParams(body);
        return body;
    }

    private Map<String, String> createJsonBody() {
        Map<String, String> body = new LinkedHashMap<String, String>();
        addIfHasText(body, "client_id", ssoProperties.getClientId());
        addIfHasText(body, "client_secret", ssoProperties.getClientSecret());
        addIfHasText(body, "username", ssoProperties.getUsername());
        addIfHasText(body, "password", ssoProperties.getPassword());
        addIfHasText(body, "grant_type", ssoProperties.getGrantType());
        addIfHasText(body, "scope", ssoProperties.getScope());
        body.putAll(ssoProperties.getBodyParams());
        return body;
    }

    private void addDefaultBodyParams(MultiValueMap<String, String> body) {
        addIfHasText(body, "client_id", ssoProperties.getClientId());
        addIfHasText(body, "client_secret", ssoProperties.getClientSecret());
        addIfHasText(body, "username", ssoProperties.getUsername());
        addIfHasText(body, "password", ssoProperties.getPassword());
        addIfHasText(body, "grant_type", ssoProperties.getGrantType());
        addIfHasText(body, "scope", ssoProperties.getScope());

        for (Map.Entry<String, String> entry : ssoProperties.getBodyParams().entrySet()) {
            addIfHasText(body, entry.getKey(), entry.getValue());
        }
    }

    private void addIfHasText(MultiValueMap<String, String> target, String key, String value) {
        if (StringUtils.hasText(value)) {
            target.add(key, value);
        }
    }

    private void addIfHasText(Map<String, String> target, String key, String value) {
        if (StringUtils.hasText(value)) {
            target.put(key, value);
        }
    }

    private Map<String, Object> parseResponse(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return Collections.emptyMap();
        }

        try {
            return objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception ex) {
            Map<String, Object> fallback = new LinkedHashMap<String, Object>();
            fallback.put("response", responseBody);
            return fallback;
        }
    }
}
