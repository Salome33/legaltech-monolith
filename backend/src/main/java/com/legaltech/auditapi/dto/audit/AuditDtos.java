package com.legaltech.auditapi.dto.audit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class AuditDtos {
    public static class ContractAuditRequest {
        @NotBlank public String contractName;
        @NotBlank @Size(min = 30) public String solidityCode;
    }
    public static class ContractAuditResponse {
        public String contractName;
        public int vulnerabilityCount;
        public List<String> findings;
        public ContractAuditResponse(String n, int c, List<String> f) { contractName=n; vulnerabilityCount=c; findings=f; }
    }
    public static class RiskScoreResponse {
        public String contractName;
        public int score;
        public String level;
        public RiskScoreResponse(String n, int s, String l) { contractName=n; score=s; level=l; }
    }
}
