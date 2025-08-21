package com.example.demo;

import com.redis.om.spring.annotations.Document;
import com.redis.om.spring.annotations.Indexed;
import com.redis.om.spring.annotations.Searchable;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.geo.Point;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Document
@Data
@NoArgsConstructor
public class Company implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    private String id;
    @Searchable
    private String name;
    @Indexed
    private Point location;
    @Indexed
    private Set<String> tags = new HashSet<String>();
    @Indexed
    private Integer numberOfEmployees;
    @Indexed
    private Integer yearFounded;
}
