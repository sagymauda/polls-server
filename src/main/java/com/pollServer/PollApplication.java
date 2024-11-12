package com.pollServer;

import lombok.extern.java.Log;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.lang.management.ManagementFactory;

@Log
@SpringBootApplication
public class PollApplication {


	public static void main(String[] args) {
		log.info("cpu = "+Runtime.getRuntime().availableProcessors() + " threads = " + ManagementFactory.getThreadMXBean().getThreadCount());
		SpringApplication.run(PollApplication.class, args);
	}

}
