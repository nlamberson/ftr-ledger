package com.ftr.ledger.repositories;

import com.ftr.ledger.entities.Incomes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IncomesRepository extends JpaRepository<Incomes, UUID> {
}
