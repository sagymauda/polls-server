package com.Survey;

import com.Survey.repository.Config;
import org.junit.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;

@SpringBootApplication
public class SurveyApplication {


	public static void main(String[] args) {


		SpringApplication.run(SurveyApplication.class, args);
	}

}
