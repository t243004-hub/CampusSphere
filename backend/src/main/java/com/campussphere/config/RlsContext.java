package com.campussphere.config;

import java.util.UUID;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

@Component
public class RlsContext {
    @PersistenceContext
    private EntityManager entityManager;

    public UUID userIdFromSubject(String subject) {
        try {
            return UUID.fromString(subject);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("The authenticated token does not contain a valid user ID.");
        }
    }

    public void apply(UUID userId) {
        String subject = userId.toString();
        String claims = "{\"sub\":\"" + subject + "\",\"role\":\"authenticated\"}";
        entityManager.createNativeQuery("select set_config('request.jwt.claim.sub', :subject, true)")
                .setParameter("subject", subject).getSingleResult();
        entityManager.createNativeQuery("select set_config('request.jwt.claims', :claims, true)")
                .setParameter("claims", claims).getSingleResult();
        entityManager.createNativeQuery("select set_config('role', 'authenticated', true)").getSingleResult();
        entityManager.createNativeQuery("select set_config('app.batch_join_code', '', true)").getSingleResult();
        entityManager.createNativeQuery("select set_config('app.study_group_join_code', '', true)").getSingleResult();
    }

    public void setBatchJoinCode(String inviteCode) {
        entityManager.createNativeQuery("select set_config('app.batch_join_code', :code, true)")
                .setParameter("code", inviteCode).getSingleResult();
    }

    public void setStudyGroupJoinCode(String inviteCode) {
        entityManager.createNativeQuery("select set_config('app.study_group_join_code', :code, true)")
                .setParameter("code", inviteCode).getSingleResult();
    }
}
