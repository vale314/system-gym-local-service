package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.utils.MembershipWithBenefit;
import com.bmastersystemgym.system_gym_web_service.repository.BenefitRepository;
import com.bmastersystemgym.system_gym_web_service.repository.MembershipRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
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

    @PersistenceContext
    private EntityManager entityManager;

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
    public List<MembershipWithBenefit> getAllMembershipsWithBenefit(){
        String sql = "SELECT m.membership_id, m.name, m.last_update_date, m.price, m.duration_days, " +
                "b.access_to_discounted_products, b.free_classes, b.access_to_premium_area " +
                "FROM membership m " +
                "INNER JOIN benefit b ON m.membership_id = b.membership_id " +
                "WHERE m.is_active = true";


        Query query = entityManager.createNativeQuery(sql);
        List<Object[]> results = query.getResultList();

        List<MembershipWithBenefit> memberships = new ArrayList<>();

        for (Object[] row : results) {
            Membership membership = new Membership();
            membership.setId(((Number) row[0]).intValue());
            membership.setName((String) row[1]);
            membership.setLastUpdateDate(((Timestamp) row[2]).toLocalDateTime());
            membership.setPrice(((Number) row[3]).doubleValue());
            membership.setDurationDays(((Number) row[4]).intValue());

            Benefit benefit = new Benefit();
            benefit.setAccessToDiscountedProducts((Boolean) row[5]);
            benefit.setFreeClasses(((Number) row[6]).intValue());
            benefit.setAccessToPremiumArea((Boolean) row[7]);

            MembershipWithBenefit membershipWithBenefit = new MembershipWithBenefit(membership, benefit);
            memberships.add(membershipWithBenefit);
        }

        return memberships;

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
