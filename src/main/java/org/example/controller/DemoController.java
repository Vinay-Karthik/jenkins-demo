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
      int unusedNumber = 100;
      return "Application is working";
   }

}
