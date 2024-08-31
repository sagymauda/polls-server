package com.pollServer.controller;

import com.pollServer.model.ApiPoll;
import com.pollServer.repository.PollsCache;
import com.pollServer.service.PollService;
import jakarta.validation.constraints.Min;
import lombok.SneakyThrows;
import org.hibernate.validator.constraints.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.*;

@RestController
@RequestMapping("/version")
public class VersionController {

    @GetMapping
    public Flux<String> versionInformation() {
        return foo();
    }

//    private String readGitProperties() {
//        try {
//            InputStream inputStream = new ClassPathResource("git.properties").getInputStream();
//            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
//            return reader.lines().collect(Collectors.joining("\n"));
//        } catch (IOException e) {
//            e.printStackTrace();
//            return "Version information could not be retrieved";
//        }
//    }

    @SneakyThrows
    private Flux<String> foo()  {
        InputStream inputStream = new ClassPathResource("git.properties").getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        return Flux.fromStream(new BufferedReader(reader).lines());
    }

}
