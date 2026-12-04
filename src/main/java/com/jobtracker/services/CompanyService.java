package com.jobtracker.services;

import com.jobtracker.dtos.CompanyDto;
import com.jobtracker.entities.Company;
import com.jobtracker.entities.User;
import com.jobtracker.repositories.ApplicationRepository;
import com.jobtracker.repositories.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final AuthService authService;

    public CompanyService(CompanyRepository companyRepository,
                          ApplicationRepository applicationRepository,
                          AuthService authService) {
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.authService = authService;
    }

    public List<CompanyDto> getAllCompanies() {
        User user = authService.getCurrentUser();
        return companyRepository.findByUser(user).stream()
                .map(company -> {
                    long count = applicationRepository.findByUser(user).stream()
                            .filter(app -> app.getCompany() != null && app.getCompany().getId().equals(company.getId()))
                            .count();
                    return CompanyDto.fromEntity(company, count);
                })
                .collect(Collectors.toList());
    }

    public CompanyDto getCompanyById(Long id) {
        User user = authService.getCurrentUser();
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (!company.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        long count = applicationRepository.findByUser(user).stream()
                .filter(app -> app.getCompany() != null && app.getCompany().getId().equals(company.getId()))
                .count();

        return CompanyDto.fromEntity(company, count);
    }

    public CompanyDto createCompany(CompanyDto companyDto) {
        User user = authService.getCurrentUser();
        Company company = new Company();
        company.setUser(user);
        company.setName(companyDto.getName());
        company.setWebsite(companyDto.getWebsite());
        company.setIndustry(companyDto.getIndustry());
        company.setLocation(companyDto.getLocation());
        company.setDescription(companyDto.getDescription());
        company.setHrContact(companyDto.getHrContact());
        company.setNotes(companyDto.getNotes());

        Company savedCompany = companyRepository.save(company);
        return CompanyDto.fromEntity(savedCompany, 0L);
    }

    public CompanyDto updateCompany(Long id, CompanyDto companyDto) {
        User user = authService.getCurrentUser();
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (!company.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        company.setName(companyDto.getName());
        company.setWebsite(companyDto.getWebsite());
        company.setIndustry(companyDto.getIndustry());
        company.setLocation(companyDto.getLocation());
        company.setDescription(companyDto.getDescription());
        company.setHrContact(companyDto.getHrContact());
        company.setNotes(companyDto.getNotes());

        Company savedCompany = companyRepository.save(company);
        long count = applicationRepository.findByUser(user).stream()
                .filter(app -> app.getCompany() != null && app.getCompany().getId().equals(company.getId()))
                .count();

        return CompanyDto.fromEntity(savedCompany, count);
    }

    public void deleteCompany(Long id) {
        User user = authService.getCurrentUser();
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (!company.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        companyRepository.delete(company);
    }

    public List<CompanyDto> searchCompanies(String query) {
        User user = authService.getCurrentUser();
        return companyRepository.findByUserAndNameContainingIgnoreCase(user, query).stream()
                .map(company -> {
                    long count = applicationRepository.findByUser(user).stream()
                            .filter(app -> app.getCompany() != null && app.getCompany().getId().equals(company.getId()))
                            .count();
                    return CompanyDto.fromEntity(company, count);
                })
                .collect(Collectors.toList());
    }
}
