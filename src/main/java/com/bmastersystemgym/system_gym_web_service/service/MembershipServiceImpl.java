package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.repository.BenefitRepository;
import com.bmastersystemgym.system_gym_web_service.repository.MembershipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MembershipServiceImpl implements MembershipService {
    @Autowired
    private final MembershipRepository membershipRepository;

    @Autowired
    private final BenefitRepository benefitRepository;

    public MembershipServiceImpl(MembershipRepository membershipRepository, BenefitRepository benefitRepository) {
        this.membershipRepository = membershipRepository;
        this.benefitRepository = benefitRepository;
    }

    @Override
    public List<Membership> getAllMemberships() {
        if(!membershipRepository.findAll().isEmpty()) {
            return membershipRepository.findAll().
                    stream().
                    filter((Membership::getActive)).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public Optional<Membership> getMembershipById(Integer id) {
        Optional<Membership> membership = membershipRepository.findById(id);
        if(membership.isPresent() && membership.get().getActive())
            return membership;
        return Optional.empty();
    }

    @Override
    public Membership saveMembership(Membership membership) {
        return membershipRepository.save(membership);
    }

    @Override
    public void deleteMembership(Integer id) {
        membershipRepository.deleteById(id);
    }

    @Transactional
    public Membership saveMembershipWithBenefit(Membership membership, Benefit benefit) {
        Membership savedMembership = membershipRepository.save(membership);


        membershipRepository.flush();

        System.out.println(savedMembership);

        if (savedMembership.getId() == null) {
            throw new IllegalStateException("No se guardó correctamente la membresía");
        }


        benefit.setMembership(savedMembership);
        System.out.println(benefit);

        benefitRepository.save(benefit);

        return savedMembership;
    }

}
