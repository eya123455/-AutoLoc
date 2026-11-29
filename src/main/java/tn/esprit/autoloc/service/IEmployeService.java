package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDto;
import java.util.List;

public interface IEmployeService {
    List<EmployeDto.Response> retrieveAllEmployes();
    EmployeDto.Response addEmploye(EmployeDto.Request employe);
    EmployeDto.Response updateEmploye(EmployeDto.Request employe);
    EmployeDto.Response retrieveEmploye(Long idEmploye);
    void removeEmploye(Long idEmploye);
    List<Employe> addEmployes(List<Employe> employes);
}
