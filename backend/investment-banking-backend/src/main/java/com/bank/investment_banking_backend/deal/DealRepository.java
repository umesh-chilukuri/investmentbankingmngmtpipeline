package com.bank.investment_banking_backend.deal;

import com.bank.investment_banking_backend.deal.model.Deal;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DealRepository extends MongoRepository<Deal, String> {
}
