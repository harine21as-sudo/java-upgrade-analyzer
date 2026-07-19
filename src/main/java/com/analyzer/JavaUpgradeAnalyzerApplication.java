package com.analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.analyzer")
public class JavaUpgradeAnalyzerApplication {

	public static void main(String[] args) {
		SpringApplication.run(JavaUpgradeAnalyzerApplication.class, args);
	}

}
