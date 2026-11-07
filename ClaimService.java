
package com.findora.findora.service;

import com.findora.findora.model.Claim;
import com.findora.findora.repository.ClaimRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;

    public ClaimService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    public Claim saveClaim(Claim claim) {
        claim.setStatus("Pending");
        return claimRepository.save(claim);
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public List<Claim> getPendingClaims() {
        return claimRepository.findByStatus("Pending");
    }

    public Claim getClaimById(Long id) {
        return claimRepository.findById(id).orElse(null);
    }

    public void updateClaimStatus(Long id, String status) {
        Claim claim = getClaimById(id);

        if (claim != null &&
                ("Approved".equals(status) || "Rejected".equals(status))) {
            claim.setStatus(status);
            claimRepository.save(claim);
        }
    }
}
