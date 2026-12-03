package com.traverse.protocoladapter;

import org.springframework.boot.SpringApplication;

public class TestProtocolAdapterApplication {

	public static void main(String[] args) {
		SpringApplication.from(ProtocolAdapterApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
