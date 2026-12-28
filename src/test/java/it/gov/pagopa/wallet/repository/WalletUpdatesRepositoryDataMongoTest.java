package it.gov.pagopa.wallet.repository;

import it.gov.pagopa.common.mongo.singleinstance.AutoConfigureSingleInstanceMongodb;
import it.gov.pagopa.wallet.model.Wallet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataMongoTest(properties = {
        "spring.mongodb.database=test",
        "de.flapdoodle.mongodb.embedded.version=4.2.24"
})
@AutoConfigureSingleInstanceMongodb
@Import(WalletUpdatesRepositoryImpl.class)
class WalletUpdatesRepositoryDataMongoTest {

    private static final String INITIATIVE_ID = "INITIATIVE_A";
    private static final String USER_ID = "USER_ID";
    private static final String FAMILY_ID = "FAMILY_ID";
    private static final long CURRENT_VERSION = 5L;

    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private WalletUpdatesRepository walletUpdatesRepository;

    @BeforeEach
    void saveWallet() {
        walletRepository.save(Wallet.builder().id("wallet").userId(USER_ID).familyId(FAMILY_ID).initiativeId(INITIATIVE_ID)
                .amountCents(500L).accruedCents(0L).nTrx(0L).counterVersion(CURRENT_VERSION).build());
    }

    @AfterEach
    void cleanData() {
        walletRepository.deleteAll();
    }

    @Test
    void updateBalance_changesOnlyBalanceAndVersion() {
        walletUpdatesRepository.updateBalance(INITIATIVE_ID, USER_ID, 100L, CURRENT_VERSION + 1);

        assertWallet(100L, 0L, 0L, CURRENT_VERSION + 1);
    }

    @ParameterizedTest
    @ValueSource(longs = {CURRENT_VERSION, CURRENT_VERSION - 1})
    void duplicateOrOutdatedVersionsLeaveTheWalletUnchanged(long version) {
        walletUpdatesRepository.updateBalance(INITIATIVE_ID, USER_ID, 100L, version);
        assertNull(walletUpdatesRepository.rewardTransaction(INITIATIVE_ID, USER_ID, LocalDateTime.now(), 100L, 400L, version));
        assertTrue(walletUpdatesRepository.rewardFamilyTransaction(INITIATIVE_ID, FAMILY_ID, LocalDateTime.now(), 100L, version));

        assertWallet(500L, 0L, 0L, CURRENT_VERSION);
    }

    @Test
    void newerVersionsAreApplied() {
        walletUpdatesRepository.rewardTransaction(INITIATIVE_ID, USER_ID, LocalDateTime.now(), 100L, 400L, CURRENT_VERSION + 1);
        assertWallet(100L, 400L, 1L, CURRENT_VERSION + 1);

        assertTrue(walletUpdatesRepository.rewardFamilyTransaction(INITIATIVE_ID, FAMILY_ID, LocalDateTime.now(), 50L, CURRENT_VERSION + 2));
        assertWallet(50L, 400L, 1L, CURRENT_VERSION + 2);
    }

    private void assertWallet(long amountCents, long accruedCents, long nTrx, long version) {
        Wallet wallet = walletRepository.findByUserIdAndInitiativeId(USER_ID, INITIATIVE_ID).orElseThrow();
        assertEquals(amountCents, wallet.getAmountCents());
        assertEquals(accruedCents, wallet.getAccruedCents());
        assertEquals(nTrx, wallet.getNTrx());
        assertEquals(version, wallet.getCounterVersion());
    }
}
