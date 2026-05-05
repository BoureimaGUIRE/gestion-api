package com.gestion.repository;

import com.gestion.entity.JournalActivite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JournalActiviteRepository extends JpaRepository<JournalActivite, Long>, JpaSpecificationExecutor<JournalActivite> {

    @Query("select distinct journal.module from JournalActivite journal where journal.module is not null order by journal.module")
    List<String> findDistinctModules();

    @Query("select distinct journal.action from JournalActivite journal where journal.action is not null order by journal.action")
    List<String> findDistinctActions();
}
