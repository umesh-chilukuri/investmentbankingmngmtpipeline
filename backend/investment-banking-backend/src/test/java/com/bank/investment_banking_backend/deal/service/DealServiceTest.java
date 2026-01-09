package com.bank.investment_banking_backend.deal.service;




import static org.mockito.ArgumentMatchers.any;

import com.bank.investment_banking_backend.common.enums.DealStage;
import com.bank.investment_banking_backend.deal.DealRepository;
import com.bank.investment_banking_backend.deal.DealService;
import com.bank.investment_banking_backend.deal.dto.AddNoteRequest;
import com.bank.investment_banking_backend.deal.dto.CreateDealRequest;
import com.bank.investment_banking_backend.deal.dto.DealResponse;
import com.bank.investment_banking_backend.deal.dto.UpdateStageRequest;
import com.bank.investment_banking_backend.deal.model.Deal;
import com.bank.investment_banking_backend.deal.model.DealNote;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DealServiceTest {

    @Mock
    private DealRepository dealRepository;

    @InjectMocks
    private DealService dealService;

    // ---------------- CREATE DEAL ----------------

    @Test
    void createDeal_shouldCreateDealSuccessfully() {

        CreateDealRequest request = new CreateDealRequest();
        request.setClientName("Acme Corp");
        request.setDealType("M&A");
        request.setSector("Manufacturing");
        request.setSummary("Initial discussion");

      Deal savedDeal = new Deal();
        //DealResponse savedDeal = dealService.createDeal();
        savedDeal.setId("1");
        savedDeal.setClientName("Acme Corp");
        savedDeal.setDealType("M&A");
        savedDeal.setSector("Manufacturing");
        savedDeal.setSummary("Initial discussion");
        savedDeal.setCurrentStage(DealStage.PROSPECT);
       // savedDeal.setNotes(new ArrayList<>());

        when(dealRepository.save(any(Deal.class))).thenReturn(savedDeal);
        DealResponse response = dealService.createDeal(request, "user1");

        assertNotNull(response);
        assertEquals("Acme Corp", response.getClientName());
        assertEquals("PROSPECT", response.getCurrentStage());
    }

    // ---------------- GET ALL DEALS ----------------

    @Test
    void getAllDeals_shouldReturnDealList() {

        Deal deal = new Deal();
        deal.setId("1");
        deal.setClientName("Test Corp");
        deal.setDealType("IPO");
        deal.setSector("IT");
        deal.setCurrentStage(DealStage.CLOSED);

        when(dealRepository.findAll())
                .thenReturn(List.of(deal));

        List<DealResponse> responses =
                dealService.getAllDeals();

        assertEquals(1, responses.size());
        assertEquals("CLOSED", responses.get(0).getCurrentStage());
    }

    // ---------------- UPDATE STAGE ----------------

    @Test
    void updateStage_shouldUpdateDealStage() {

        // Arrange
        Deal deal = new Deal();
        deal.setId("2");
        deal.setCurrentStage(DealStage.PROSPECT);

        UpdateStageRequest request = new UpdateStageRequest();
        request.setStage("CLOSED");

        when(dealRepository.findById("2")).thenReturn(Optional.of(deal));

        when(dealRepository.save(any(Deal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DealResponse response = dealService.updateStage("2", request);

        // Assert
        assertNotNull(response);
        assertEquals("CLOSED", response.getCurrentStage());
    }

    @Test
    void addNote_shouldAddNote() {

        // Arrange
        Deal deal = new Deal();
        deal.setId("1");
        deal.setCurrentStage(DealStage.PROSPECT);
        AddNoteRequest request = new AddNoteRequest();
        request.setNote("Important discussion");

        when(dealRepository.findById("1")).thenReturn(Optional.of(deal));

        when(dealRepository.save(any(Deal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DealResponse updated = dealService.addNote("1", "user1", request);

        // Assert
        assertEquals(1, updated.getNotes().size());
        assertEquals("Important discussion",
                updated.getNotes().get(0).getNote());
    }


    @Test
    void updateDealValue_shouldUpdateValue() {

        Deal deal = new Deal();
        deal.setId("1");
        deal.setCurrentStage(DealStage.PROSPECT);
        when(dealRepository.findById("1")).thenReturn(Optional.of(deal));
        when(dealRepository.save(any(Deal.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DealResponse updated = dealService.updateDealValue("1", 5000L);

        assertEquals(5000L, updated.getDealValue());
    }

    @Test
    void deleteDeal_shouldDelete() {

        when(dealRepository.existsById("1"))
                .thenReturn(true);

        dealService.deleteDeal("1");

        verify(dealRepository).deleteById("1");
    }
    @Test
    void getDealById_shouldReturnDeal() {

        Deal deal = new Deal();
        deal.setId("1");
        deal.setClientName("Client");
        deal.setCurrentStage(DealStage.PROSPECT);
        when(dealRepository.findById("1")).thenReturn(Optional.of(deal));
        DealResponse response = dealService.getDealById("1");
        assertEquals("Client", response.getClientName());
    }



}

