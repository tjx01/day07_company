package com.example.company;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/companies")
public class CompanyController {
    private final List<Company> companies = new ArrayList<>();
    private int id = 0;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Company createCompany(@RequestBody Company company) {
        int id = ++this.id;
        Company newCompany = new Company(id, company.name());
        companies.add(newCompany);
        return newCompany;
    }

    @GetMapping("/{id}")
    public Company getCompanyById(@PathVariable int id) {
        return companies.stream()
                .filter(company -> company.id() == id)
                .findFirst()
                .orElse(null);
    }

    @GetMapping
    public List<Company> getAllCompanies(@RequestParam(required = false) Integer page, @RequestParam(required = false) Integer pageSize
    ) {
        if (page == null || pageSize == null) {
            return companies;
        }
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, companies.size());
        return companies.subList(fromIndex, toIndex);
    }

    @PutMapping
    public Company updateCompany(@RequestBody Company updatedCompany) {
        return companies.stream()
                .filter(company -> company.id().equals(updatedCompany.id()))
                .findFirst()
                .map(company -> {
                    companies.remove(company);
                    companies.add(updatedCompany);
                    return updatedCompany;
                })
                .orElse(null);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompany( @PathVariable String id) {
        companies.removeIf(company -> company.id().toString().equals(id));
    }

    public void clear() {
        companies.clear();
        id = 0;
    }
}

