package com.pollServer;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.lang.management.ManagementFactory;

@SpringBootApplication
public class PollApplication {

	public static void main(String[] args) {
		Logger logger = LogManager.getLogger(PollApplication.class);
		logger.info("Available Processors : "+Runtime.getRuntime().availableProcessors() + " Number of threads " + ManagementFactory.getThreadMXBean().getThreadCount());
		SpringApplication.run(PollApplication.class, args);
	}

}
