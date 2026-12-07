package pl.training.payments.application;

class InMemoryCardRepositoryContractTest extends CardRepositoryContractTest {

    private final CardRepository repository = new InMemoryCardRepository();

    @Override
    protected CardRepository repository() {
        return repository;
    }

}
