package com.legaltech.auditapi.service;

import com.legaltech.auditapi.dto.audit.AuditDtos;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuditServices {
    public AuditDtos.ContractAuditResponse analyze(AuditDtos.ContractAuditRequest req) {
        String code = req.solidityCode.toLowerCase();
        List<String> findings = new ArrayList<>();
        if (code.contains("tx.origin")) findings.add("El uso de tx.origin puede ser inseguro.");
        if (code.contains(".call{value:") || code.contains("call.value(")) findings.add("Se detecto una llamada de bajo nivel con transferencia de valor.");
        if (code.contains("selfdestruct")) findings.add("Se detecto el uso de selfdestruct.");
        if (code.contains("withdraw") && !code.contains("nonreentrant")) findings.add("Existe un patron withdraw sin proteccion nonReentrant.");
        return new AuditDtos.ContractAuditResponse(req.contractName, findings.size(), findings);
    }
    public AuditDtos.RiskScoreResponse score(AuditDtos.ContractAuditResponse report) {
        int score = Math.min(report.vulnerabilityCount * 20, 100);
        String level = score >= 70 ? "HIGH" : score >= 40 ? "MEDIUM" : "LOW";
        return new AuditDtos.RiskScoreResponse(report.contractName, score, level);
    }
}
