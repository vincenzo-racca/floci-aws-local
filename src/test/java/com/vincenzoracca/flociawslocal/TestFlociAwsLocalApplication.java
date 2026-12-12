package com.vincenzoracca.flociawslocal;

import org.springframework.boot.SpringApplication;

public class TestFlociAwsLocalApplication {

	public static void main(String[] args) {
		SpringApplication.from(FlociAwsLocalApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
