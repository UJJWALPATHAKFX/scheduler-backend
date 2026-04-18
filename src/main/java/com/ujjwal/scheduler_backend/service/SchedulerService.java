package com.ujjwal.scheduler_backend.service;

import com.ujjwal.scheduler_backend.model.Process;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SchedulerService {

    // ── FCFS ────────────────────────────────────────────────
    public List<Process> fcfs(List<Process> input) {
        List<Process> processes = deepCopy(input);
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));

        int currentTime = 0;
        for (Process p : processes) {
            if (currentTime < p.getArrivalTime())
                currentTime = p.getArrivalTime();

            p.setCompletionTime(currentTime + p.getBurstTime());
            p.setTurnaroundTime(p.getCompletionTime() - p.getArrivalTime());
            p.setWaitingTime(p.getTurnaroundTime() - p.getBurstTime());
            currentTime = p.getCompletionTime();
        }
        return processes;
    }

    // ── SRTF ────────────────────────────────────────────────
    public List<Process> srtf(List<Process> input) {
        List<Process> processes = deepCopy(input);
        int n = processes.size();
        int completed = 0;
        int currentTime = 0;

        while (completed != n) {
            Process shortest = null;
            int minRemaining = Integer.MAX_VALUE;

            for (Process p : processes) {
                if (p.getArrivalTime() <= currentTime
                        && p.getRemainingTime() > 0
                        && p.getRemainingTime() < minRemaining) {
                    minRemaining = p.getRemainingTime();
                    shortest = p;
                }
            }

            if (shortest == null) {
                currentTime++;
                continue;
            }

            shortest.setRemainingTime(shortest.getRemainingTime() - 1);
            currentTime++;

            if (shortest.getRemainingTime() == 0) {
                completed++;
                shortest.setCompletionTime(currentTime);
                shortest.setTurnaroundTime(shortest.getCompletionTime() - shortest.getArrivalTime());
                shortest.setWaitingTime(shortest.getTurnaroundTime() - shortest.getBurstTime());
            }
        }
        return processes;
    }

    // ── ROUND ROBIN ─────────────────────────────────────────
    public List<Process> roundRobin(List<Process> input, int quantum) {
        List<Process> processes = deepCopy(input);
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));

        int n = processes.size();
        int currentTime = 0;
        int completed = 0;
        int i = 1;

        Queue<Process> queue = new LinkedList<>();
        queue.add(processes.get(0));

        while (completed != n) {
            if (queue.isEmpty()) {
                currentTime = processes.get(i).getArrivalTime();
                queue.add(processes.get(i));
                i++;
            }

            Process p = queue.poll();
            int runTime = Math.min(quantum, p.getRemainingTime());
            p.setRemainingTime(p.getRemainingTime() - runTime);
            currentTime += runTime;

            while (i < n && processes.get(i).getArrivalTime() <= currentTime) {
                queue.add(processes.get(i));
                i++;
            }

            if (p.getRemainingTime() > 0) {
                queue.add(p);
            } else {
                p.setCompletionTime(currentTime);
                p.setTurnaroundTime(p.getCompletionTime() - p.getArrivalTime());
                p.setWaitingTime(p.getTurnaroundTime() - p.getBurstTime());
                completed++;
            }
        }
        return processes;
    }

    // ── DEEP COPY ────────────────────────────────────────────
    private List<Process> deepCopy(List<Process> input) {
        List<Process> copy = new ArrayList<>();
        for (Process p : input) {
            copy.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime()));
        }
        return copy;
    }
}