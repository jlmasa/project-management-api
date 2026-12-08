package com.jlmasa.pms_backend.assignment.web;

import com.jlmasa.pms_backend.assignment.dto.ManHoursReportRow;
import com.jlmasa.pms_backend.assignment.service.ManHoursReportService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports/man-hours")
public class ManHoursReportController {

    private final ManHoursReportService reportService;

    public ManHoursReportController(ManHoursReportService reportService){
        this.reportService = reportService;
    }

    @GetMapping("/assignments")
    public List<ManHoursReportRow> perAssignment(PmsPrincipal principal,
                                                 @RequestParam UUID employeeMembershipId, @RequestParam(required = false) UUID departmentId,
                                                 @RequestParam(required = false) UUID projectId, @RequestParam LocalDate from, @RequestParam LocalDate to){
        if (to.isBefore(from)){
            throw new IllegalArgumentException("'to' must not be from 'from'");
        }
        return reportService.report(principal, employeeMembershipId, departmentId, projectId, from, to);
    }

    @GetMapping
    public Map<String, Long> grouped(PmsPrincipal principal, @RequestParam String groupBy,
                                     @RequestParam LocalDate from, @RequestParam LocalDate to){
        if (!java.util.Set.of("employee","department", "project", "task").contains(groupBy)){
            throw new IllegalArgumentException("groupBy must be one of employee, department, project, task.");
        }
        if (to.isBefore(from)){
            throw new IllegalArgumentException("'to' must not be before 'from'.");
        }
        return reportService.grouped(principal, groupBy, from, to);
    }
}
