package com.example.grafana_prometheus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class GrafanaPrometheusApplication {

	private static final Logger logger =  LoggerFactory.getLogger("GrafanaPrometheusApplication.class");

	@GetMapping()
	public String getMessage(){
		logger.info("Hello Human ~ INFO");
		return "Hello Human!";
	}

	public static void main(String[] args) {
		SpringApplication.run(GrafanaPrometheusApplication.class, args);
	}

}
