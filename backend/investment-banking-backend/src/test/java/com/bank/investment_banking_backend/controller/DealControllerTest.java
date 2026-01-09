package com.bank.investment_banking_backend.controller;

import com.bank.investment_banking_backend.common.enums.DealStage;
import com.bank.investment_banking_backend.deal.DealController;
import com.bank.investment_banking_backend.deal.DealService;
import com.bank.investment_banking_backend.deal.dto.DealResponse;

import com.bank.investment_banking_backend.deal.model.Deal;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class DealControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private DealService dealService;

        @Test
        void getAllDeals_shouldReturnList() throws Exception {

                DealResponse response = new DealResponse(
                                "1",
                                "Acme Corp",
                                "M&A",
                                "Manufacturing",
                                "Initial discussion",
                                "PROSPECT",
                                5000000L);

                when(dealService.getAllDeals())
                                .thenReturn(List.of(response));

                mockMvc.perform(get("/api/deals"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true))
                                .andExpect(jsonPath("$.data[0].clientName").value("Acme Corp"));
        }

        @Test
        void createDeal_shouldReturn200() throws Exception {

            DealResponse response = new DealResponse(
                    "1",
                    "Client",
                    "M&A",
                    "IT",
                    "summary",
                    "PROSPECT",
                    1000L
            );

                when(dealService.createDeal(any(), anyString()))
                                .thenReturn(response);

                mockMvc.perform(post("/api/deals")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    {
                                                      "clientName": "Client",
                                                      "dealType": "M&A",
                                                      "sector": "IT",
                                                      "summary": "summary"
                                                    }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(true));
                // .andExpect(jsonPath("$.data.clientName").value("Client"));
        }

        @Test
        void getDealById_shouldReturnDeal() throws Exception {

                DealResponse response = new DealResponse("1", "Client", "M&A", "IT",
                                "summary", "PROSPECT", 1000L);

                when(dealService.getDealById("1"))
                                .thenReturn(response);

                mockMvc.perform(get("/api/deals/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.data.clientName").value("Client"));
        }

        @Test
        void updateStage_shouldWork() throws Exception {

            DealResponse response = new DealResponse(
                    "1",
                    "Client",
                    "M&A",
                    "IT",
                    "summary",
                    "CLOSED",
                    1000L
            );

                when(dealService.updateStage(anyString(), any()))
                                .thenReturn(response);

                mockMvc.perform(patch("/api/deals/1/stage")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    { "stage": "CLOSED" }
                                                """))
                                .andExpect(status().isOk());
        }

        @Test
        void addNote_shouldWork() throws Exception {

            DealResponse response = new DealResponse(
                    "1",
                    "Client",
                    "M&A",
                    "IT",
                    "summary",
                    "PROSPECT",
                    1000L
            );

                when(dealService.addNote(anyString(), anyString(), any()))
                                .thenReturn(response);

                mockMvc.perform(post("/api/deals/1/notes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                    { "note": "Important note" }
                                                """))
                                .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        void updateValue_shouldWork() throws Exception {

            DealResponse response = new DealResponse(
                    "1",
                    "Client",
                    "M&A",
                    "IT",
                    "summary",
                    "PROSPECT",
                    1000L
            );

                when(dealService.updateDealValue("1", 1000L))
                                .thenReturn(response);

                mockMvc.perform(patch("/api/deals/1/value")
                                .param("value", "1000"))
                                .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        void deleteDeal_shouldWork() throws Exception {

                mockMvc.perform(delete("/api/deals/1"))
                                .andExpect(status().isOk());
        }

}
