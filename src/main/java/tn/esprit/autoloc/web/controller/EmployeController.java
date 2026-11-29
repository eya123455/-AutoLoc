package tn.esprit.autoloc.web.controller;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDto;
import java.util.List;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService employeService;

    @GetMapping
    public List<EmployeDto.Response> retrieveAllEmployes() {
        return employeService.retrieveAllEmployes();
    }

    @PostMapping
    public EmployeDto.Response addEmploye(@Valid @RequestBody EmployeDto.Request employe) {
        return employeService.addEmploye(employe);
    }

    @PutMapping
    public EmployeDto.Response updateEmploye(@Valid @RequestBody EmployeDto.Request employe) {
        return employeService.updateEmploye(employe);
    }

    @GetMapping("/{id}")
    public EmployeDto.Response retrieveEmploye(@PathVariable Long id) {
        return employeService.retrieveEmploye(id);
    }

    @DeleteMapping("/{id}")
    public void removeEmploye(@PathVariable Long id) {
        employeService.removeEmploye(id);
    }
}
