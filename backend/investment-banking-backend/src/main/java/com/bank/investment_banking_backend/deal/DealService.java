package com.bank.investment_banking_backend.deal;


import com.bank.investment_banking_backend.common.enums.DealStage;
import com.bank.investment_banking_backend.common.exception.ResourceNotFoundException;
import com.bank.investment_banking_backend.deal.dto.AddNoteRequest;
import com.bank.investment_banking_backend.deal.dto.CreateDealRequest;
import com.bank.investment_banking_backend.deal.dto.DealResponse;
import com.bank.investment_banking_backend.deal.dto.UpdateDealRequest;
import com.bank.investment_banking_backend.deal.dto.UpdateStageRequest;
import com.bank.investment_banking_backend.deal.model.Deal;
import com.bank.investment_banking_backend.deal.model.DealNote;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DealService {

    private final DealRepository dealRepository;

    public DealService(DealRepository dealRepository) {
        this.dealRepository = dealRepository;
    }

    private DealResponse toDealResponse(Deal deal) {
        return new DealResponse(
                deal.getId(),
                deal.getClientName(),
                deal.getDealType(),
                deal.getSector(),
                deal.getSummary(),
                deal.getCurrentStage().name(),
                deal.getDealValue(),
                deal.getNotes()
        );
    }

    public DealResponse createDeal(CreateDealRequest request, String userId) {

        Deal deal = new Deal(
                request.getClientName(),
                request.getDealType(),
                request.getSector(),
                request.getSummary() != null ? request.getSummary() : "",
                userId
        );

        Deal savedDeal = dealRepository.save(deal);
        return toDealResponse(savedDeal);
    }

    public DealResponse updateStage(String dealId, UpdateStageRequest request) {

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found"));

        DealStage stage = DealStage.valueOf(request.getStage());
        deal.setCurrentStage(stage);

        Deal savedDeal = dealRepository.save(deal);
        return toDealResponse(savedDeal);
    }

    public DealResponse addNote(String dealId, String userId, AddNoteRequest request) {

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found"));

        deal.addNote(new DealNote(userId, request.getNote()));

        Deal savedDeal = dealRepository.save(deal);
        return toDealResponse(savedDeal);
    }

    public DealResponse updateDeal(String dealId, UpdateDealRequest request) {
        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found"));

        if (request.getClientName() != null) {
            deal.setClientName(request.getClientName());
        }
        if (request.getDealType() != null) {
            deal.setDealType(request.getDealType());
        }
        if (request.getSector() != null) {
            deal.setSector(request.getSector());
        }
        if (request.getSummary() != null) {
            deal.setSummary(request.getSummary());
        }

        Deal savedDeal = dealRepository.save(deal);
        return toDealResponse(savedDeal);
    }

    public DealResponse updateDealValue(String dealId, Long value) {

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found"));

        deal.setDealValue(value);
        Deal savedDeal = dealRepository.save(deal);
        return toDealResponse(savedDeal);
    }

    public void deleteDeal(String dealId) {
        if (!dealRepository.existsById(dealId)) {
            throw new ResourceNotFoundException("Deal not found");
        }
        dealRepository.deleteById(dealId);
    }


    public List<DealResponse> getAllDeals() {

        return dealRepository.findAll()
                .stream()
                .map(this::toDealResponse)
                .toList();
    }


    public DealResponse getDealById(String dealId) {

        Deal deal = dealRepository.findById(dealId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deal not found"));

        return new DealResponse(
                deal.getId(),
                deal.getClientName(),
                deal.getDealType(),
                deal.getSector(),
                deal.getSummary(),
                deal.getCurrentStage().name(),
                deal.getDealValue(),
                deal.getNotes()
        );
    }
}