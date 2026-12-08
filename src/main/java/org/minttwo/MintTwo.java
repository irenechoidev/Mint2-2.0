package org.minttwo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("org.minttwo.configurations")
@ComponentScan("org.minttwo.controllers")
@ComponentScan("org.minttwo.services")
@ComponentScan("org.minttwo.agent")
@ComponentScan("org.minttwo.security")
public class MintTwo {
    public static void main(String[] args) {
        SpringApplication.run(MintTwo.class, args);
    }
}