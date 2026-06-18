package com.semijoiaserp.controller.web;

import com.semijoiaserp.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auditoria")
public class AuditoriaWebController {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("logs", auditLogRepository.findAll(
            PageRequest.of(0, 300, Sort.by(Sort.Direction.DESC, "dataOperacao"))).getContent());
        return "auditoria/lista";
    }
}
