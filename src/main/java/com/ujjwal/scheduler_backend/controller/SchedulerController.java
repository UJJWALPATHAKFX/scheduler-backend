package com.ujjwal.scheduler_backend.controller;

import com.ujjwal.scheduler_backend.model.Process;
import com.ujjwal.scheduler_backend.service.SchedulerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/scheduler")
@CrossOrigin(origins = "*")
public class SchedulerController {

    @Autowired
    private SchedulerService schedulerService;

    @PostMapping("/fcfs")
    public Map<String, Object> fcfs(@RequestBody List<Process> processes) {
        List<Process> result = schedulerService.fcfs(processes);
        return buildResponse(result);
    }

    @PostMapping("/srtf")
    public Map<String, Object> srtf(@RequestBody List<Process> processes) {
        List<Process> result = schedulerService.srtf(processes);
        return buildResponse(result);
    }

    @PostMapping("/rr")
    public Map<String, Object> rr(@RequestBody Map<String, Object> body) {
        List<Map<String, Integer>> rawList =
                (List<Map<String, Integer>>) body.get("processes");
        int quantum = (int) body.get("quantum");

        List<Process> processes = new ArrayList<>();
        for (Map<String, Integer> map : rawList) {
            processes.add(new Process(
                    map.get("pid"),
                    map.get("arrivalTime"),
                    map.get("burstTime")
            ));
        }

        List<Process> result = schedulerService.roundRobin(processes, quantum);
        return buildResponse(result);
    }

    private Map<String, Object> buildResponse(List<Process> processes) {
        double avgWT = processes.stream()
                .mapToInt(Process::getWaitingTime)
                .average().orElse(0);

        double avgTAT = processes.stream()
                .mapToInt(Process::getTurnaroundTime)
                .average().orElse(0);

        Map<String, Object> response = new HashMap<>();
        response.put("processes", processes);
        response.put("avgWaitingTime", Math.round(avgWT * 100.0) / 100.0);
        response.put("avgTurnaroundTime", Math.round(avgTAT * 100.0) / 100.0);
        return response;
    }
}