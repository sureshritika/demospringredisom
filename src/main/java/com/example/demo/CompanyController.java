package com.example.demo;

import org.checkerframework.checker.units.qual.C;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.geo.Point;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    @Autowired
    CompanyRepository repository;

    @Autowired
    CompanyService service;

    @GetMapping("name/{name}")
    List<Company> byName(@PathVariable("name") String name) {
        return repository.findByName(name);
    }

    @GetMapping("byNoEmployees/{no}")
    List<Company> byNoEmployees(@PathVariable("no") Integer no) {
        return repository.findByNumberOfEmployees(no);
    }

    @PostMapping("add2/{name}")
    Company add2(@PathVariable("name") String name) {
        return service.add(name);
    }

    @PostMapping("add/{name}")
    Company add(@PathVariable("name") String name) {
        Company company = new Company();
        company.setId(name);
        company.setName(name + " company");
        company.setTags(new HashSet<>(Arrays.asList("one", "two")));
        company.setLocation(new Point(10,15));
        company.setYearFounded(2020);
        company.setNumberOfEmployees(10);
        return repository.save(company);
    }

    @PostMapping("addMany/{name}/{name2}")
    List<Company> addMany(@PathVariable("name") String name, @PathVariable("name2") String name2) {
        Company company = new Company();
        company.setId(name);
        company.setName(name + " company");
        company.setTags(new HashSet<>(Arrays.asList("one", "two")));
        company.setLocation(new Point(10,15));
        company.setYearFounded(2020);
        company.setNumberOfEmployees(10);
        Company company2 = new Company();
        company2.setId(name2);
        company2.setName(name2 + " company");
        company2.setTags(new HashSet<>(Arrays.asList("one", "two")));
        company2.setLocation(new Point(10,15));
        company2.setYearFounded(2020);
        company2.setNumberOfEmployees(10);
        List<Company> companies= Arrays.asList(company, company2);
        return repository.saveAll(companies);
    }
}
