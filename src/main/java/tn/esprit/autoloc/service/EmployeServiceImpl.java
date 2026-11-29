package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.EmployeRepository;
import tn.esprit.autoloc.web.EntityNotFoundException;
import tn.esprit.autoloc.web.InvalidRequestException;
import tn.esprit.autoloc.web.dto.EmployeDto;
import tn.esprit.autoloc.web.mapper.EmployeMapper;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final EmployeRepository employeRepository;

    @Override
    public List<EmployeDto.Response> retrieveAllEmployes() {
        return employeRepository.findAll().stream().map(EmployeMapper::toResponse).toList();
    }

    @Override
    public EmployeDto.Response addEmploye(EmployeDto.Request employe) {
        return EmployeMapper.toResponse(employeRepository.save(EmployeMapper.toNewEntity(employe)));
    }

    @Override
    public EmployeDto.Response updateEmploye(EmployeDto.Request employe) {
        if (employe.idEmploye() == null) {
            throw new InvalidRequestException("L'identifiant de l'employé est obligatoire pour la mise à jour.");
        }
        retrieveEmployeEntity(employe.idEmploye());
        return EmployeMapper.toResponse(employeRepository.save(EmployeMapper.toEntity(employe)));
    }

    @Override
    public EmployeDto.Response retrieveEmploye(Long idEmploye) {
        return EmployeMapper.toResponse(retrieveEmployeEntity(idEmploye));
    }

    @Override
    public void removeEmploye(Long idEmploye) {
        retrieveEmployeEntity(idEmploye);
        employeRepository.deleteById(idEmploye);
    }

    private Employe retrieveEmployeEntity(Long idEmploye) {
        return employeRepository.findById(idEmploye)
                .orElseThrow(() -> new EntityNotFoundException("Employé " + idEmploye + " introuvable."));
    }

    @Override
    public List<Employe> addEmployes(List<Employe> employes) {
        return employeRepository.saveAll(employes);
    }
}
