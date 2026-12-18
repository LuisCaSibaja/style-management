package com.stylemanagement.style_management;

import org.springframework.boot.SpringApplication;

public class TestStyleManagementApplication {

	public static void main(String[] args) {
		SpringApplication.from(StyleManagementApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
