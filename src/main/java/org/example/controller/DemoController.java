package org.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

   @GetMapping("/display")
   public String display() {
      return "Application working perfectly";
   }

   @GetMapping("/bug")
   public String bug() {
      String text = null;
      return text.toUpperCase(); // SonarQube Bug (S2259): NullPointerException will be thrown
   }
}
