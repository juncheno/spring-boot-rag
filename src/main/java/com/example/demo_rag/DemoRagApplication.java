package com.example.demo_rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
//@EnableAutoConfiguration(exclude = {OpenAiAutoConfiguration.class})
public class DemoRagApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoRagApplication.class, args);
	}

}
