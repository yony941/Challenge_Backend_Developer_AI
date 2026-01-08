package com.hackerrank.sample.repository;

import com.hackerrank.sample.model.ModelCompare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("modelCompareRepository")
public interface ModelCompareRepository extends JpaRepository<ModelCompare, Long> {

}