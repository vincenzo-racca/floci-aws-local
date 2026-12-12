package com.vincenzoracca.flociawslocal;

import org.springframework.boot.SpringApplication;

public class TestDynamoCrudApplication {

	public static void main(String[] args) {
		SpringApplication.from(FlociAwsLocalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
