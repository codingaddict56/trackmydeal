package com.pricewatch.ingester;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication   //tells Spring Boot to start and scan all classes automatically.
@EnableScheduling      //tells Spring "I have scheduled tasks, enable them." Without this our price simulator never fires.
public class PriceIngesterApplication {

    public static void main(String[] args){
        SpringApplication.run(PriceIngesterApplication.class, args);
    }

}
