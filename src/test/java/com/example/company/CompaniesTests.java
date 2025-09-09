package com.example.company;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CompaniesTests {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CompanyController companyController;

    @BeforeEach
    public void setup() {
        companyController.clear();
    }

    @Test
    void should_return_created_company_when_post() throws Exception {
        String requestBody = """
                {
                "name": "Spring"
                }
                """;
        MockHttpServletRequestBuilder request = post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Spring"));
    }

    @Test
    void should_return_company_when_get_company_by_id() throws Exception {
        Company company = new Company(null, "Spring");
        Company expect = companyController.createCompany(company);
        MockHttpServletRequestBuilder request = get("/companies/" + expect.id())
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expect.id()))
                .andExpect(jsonPath("$.name").value(expect.name()));

    }

    @Test
    void should_return_companies_when_list() throws Exception {
        Company company1 = new Company(null, "Spring");
        Company company2 = new Company(null, "Java");
        companyController.createCompany(company1);
        companyController.createCompany(company2);
        MockHttpServletRequestBuilder request = get("/companies")
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

    }

    @Test
    void should_return_list_when_get_companies_by_page_and_page_size() throws Exception {
        for (int i = 0; i < 10; i++) {
            companyController.createCompany(new Company(null, "Company" + i));
        }

        MockHttpServletRequestBuilder request = get("/companies?page=1&pageSize=5")
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void should_return_updated_employee_when_update() throws Exception {
        String requestBody = """
                {
                "id": 1,
                "name": "Java"
                }
                """;
        companyController.createCompany(new Company(null, "Spring"));
        Company expect = new Company(1, "Java");
        MockHttpServletRequestBuilder request = put("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(expect.name()));
    }

    @Test
    void should_return_isNoContent_when_delete_employee_by_id() throws Exception {
        Company company = new Company(null, "Spring");
        Company expect = companyController.createCompany(company);
        MockHttpServletRequestBuilder request = delete("/companies/" + expect.id())
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isNoContent());
    }
}
