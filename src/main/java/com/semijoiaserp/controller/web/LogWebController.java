package com.semijoiaserp.controller.web;

import com.semijoiaserp.repository.ApplicationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/logs")
public class LogWebController {

    @Autowired
    private ApplicationLogRepository repository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("logs", repository.findAll(
            PageRequest.of(0, 300, Sort.by(Sort.Direction.DESC, "dataLog"))).getContent());
        return "log/lista";
    }
}
