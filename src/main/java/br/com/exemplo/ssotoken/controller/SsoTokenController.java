package br.com.exemplo.ssotoken.controller;

import br.com.exemplo.ssotoken.dto.SsoTokenResponse;
import br.com.exemplo.ssotoken.service.SsoTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sso")
public class SsoTokenController {

    private final SsoTokenService ssoTokenService;

    public SsoTokenController(SsoTokenService ssoTokenService) {
        this.ssoTokenService = ssoTokenService;
    }

    @GetMapping("/token")
    public ResponseEntity<SsoTokenResponse> gerarToken() {
        return ResponseEntity.ok(ssoTokenService.gerarToken());
    }
}
