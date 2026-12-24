package org.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicInteger;

@RestController
public class DemoController {

//   @GetMapping("/display")
//   public Object display() {
//      throw new RuntimeException("This is a runtime exception");
//   }

   @GetMapping("/display")
   public String display() {
      return "This is a display method";
   }

//   @GetMapping("/bug") // S2204 bug , tried S1481
//   public String bug() {
//      AtomicInteger number = new AtomicInteger(100);
//      if (number.equals(new AtomicInteger(100))) {
//         return "Values are equal";
//      }
//      return "Values are different";
//   }

   @GetMapping("/bug")
   public String bug() {
      AtomicInteger number = new AtomicInteger(100);
      if (number.get() == 100) {
         return "Values are equal";
      }
      return "Values are different";
   }
}
