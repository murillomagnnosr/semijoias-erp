package com.semijoiaserp.log;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Registra eventos de autenticação (RF27 - falhas de autenticação e login).
 */
@Component
public class AuthEventListener {

    @Autowired
    private ApplicationLogService applicationLogService;

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        applicationLogService.autenticacao(true, event.getAuthentication().getName(), null);
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        String login = event.getAuthentication() != null ? String.valueOf(event.getAuthentication().getName()) : "?";
        applicationLogService.autenticacao(false, login, event.getException().getMessage());
    }
}
