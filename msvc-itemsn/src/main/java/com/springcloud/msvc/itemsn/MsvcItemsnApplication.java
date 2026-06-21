package com.springcloud.msvc.itemsn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableAutoConfiguration(exclude = {
		DataSourceAutoConfiguration.class
})
@EnableFeignClients
public class MsvcItemsnApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsvcItemsnApplication.class, args);
	}

}
