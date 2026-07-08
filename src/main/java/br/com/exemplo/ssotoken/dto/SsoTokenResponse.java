package br.com.exemplo.ssotoken.dto;

import java.util.Map;

public class SsoTokenResponse {

    private String token;
    private Integer statusCode;
    private Map<String, Object> responseBody;
    private String rawResponse;

    public SsoTokenResponse() {
    }

    public SsoTokenResponse(String token, Integer statusCode, Map<String, Object> responseBody, String rawResponse) {
        this.token = token;
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.rawResponse = rawResponse;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Integer statusCode) {
        this.statusCode = statusCode;
    }

    public Map<String, Object> getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(Map<String, Object> responseBody) {
        this.responseBody = responseBody;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }
}
