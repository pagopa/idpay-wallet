package it.gov.pagopa.wallet.repository;

import it.gov.pagopa.wallet.model.RewardRule;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RewardRuleRepository extends MongoRepository<RewardRule, String> {
}
