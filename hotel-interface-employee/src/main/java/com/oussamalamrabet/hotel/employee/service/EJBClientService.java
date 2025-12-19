package com.oussamalamrabet.hotel.employee.service;

import com.oussamalamrabet.hotel.common.service.FacturationService;
import com.oussamalamrabet.hotel.common.service.PaiementService;
import com.oussamalamrabet.hotel.ejb.service.FacturationServiceImpl;
import com.oussamalamrabet.hotel.ejb.service.PaiementServiceImpl;
import com.oussamalamrabet.hotel.ejb.service.ValidationMetierService;
import com.oussamalamrabet.hotel.ejb.service.TestIntegrationService;

/**
 * Service client pour l'accès aux EJB
 * Simule l'injection EJB pour les tests
 */
public class EJBClientService {
    private static EJBClientService instance;

    private final FacturationService facturationService;
    private final PaiementService paiementService;
    private final ValidationMetierService validationMetierService;
    private final TestIntegrationService testIntegrationService;

    private EJBClientService() {
        // Simulation de l'injection EJB - en production cela se ferait via JNDI
        this.facturationService = new FacturationServiceImpl();
        this.paiementService = new PaiementServiceImpl();
        this.validationMetierService = new ValidationMetierService();
        this.testIntegrationService = new TestIntegrationService();
    }

    public static synchronized EJBClientService getInstance() {
        if (instance == null) {
            instance = new EJBClientService();
        }
        return instance;
    }

    public FacturationService getFacturationService() {
        return facturationService;
    }

    public PaiementService getPaiementService() {
        return paiementService;
    }

    public ValidationMetierService getValidationMetierService() {
        return validationMetierService;
    }

    public TestIntegrationService getTestIntegrationService() {
        return testIntegrationService;
    }
}
