package com.pollServer.controller;

import com.pollServer.model.ApiPoll;
import com.pollServer.service.PollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private PollService pollService;

    @GetMapping
    public ResponseEntity<Flux<ApiPoll>> all() {
        return ResponseEntity.ok(pollService.getAllForAdmin());
    }
}
