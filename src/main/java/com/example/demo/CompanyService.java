package com.example.demo;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;

@Service
@CacheConfig(cacheNames = "CompanyCache")
public class CompanyService {

    @Cacheable(key = "'add_' + #name")
    public Company add(String name) {
        Company company = new Company();
        company.setId("id");
        company.setName(name);
        company.setTags(new HashSet<>(Arrays.asList("one", "two")));
        company.setLocation(new Point(10,15));
        company.setYearFounded(2020);
        company.setNumberOfEmployees(10);
        System.out.println("added company: " + company);
        return company;
    }
}
