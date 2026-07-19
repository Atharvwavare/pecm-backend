package com.crudapplication.pecm.controller;


import com.crudapplication.pecm.dto.DashboardDto;
import com.crudapplication.pecm.service.DashboardService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/dashboard")
@CrossOrigin("http://localhost:5173")
@AllArgsConstructor
public class DashboardController {

    private DashboardService dashboardService;
    @GetMapping
    public ResponseEntity<DashboardDto> getDashboard( @RequestParam int month,
                                                      @RequestParam int year){

        return ResponseEntity.ok(dashboardService.getDashboardData(month,year));
    }

}
