package org.example.sampledemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "org.example")
public class SampleDemoApplication {
   public static void main(String[] args) {
      SpringApplication.run(SampleDemoApplication.class, args);
   }

}
