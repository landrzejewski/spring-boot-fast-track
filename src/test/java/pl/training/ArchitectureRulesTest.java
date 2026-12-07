package pl.training;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import pl.training.payments.application.CardRepository;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(packages = "pl.training", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule payments_layers = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("Domain").definedBy("..payments.domain..")
            .layer("Application").definedBy("..payments.application..")
            .layer("Adapters").definedBy("..payments.adapters..")
            .layer("Configuration").definedBy("pl.training.payments")
            .whereLayer("Adapters").mayOnlyBeAccessedByLayers("Configuration")
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Adapters", "Configuration")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Adapters", "Configuration");

    @ArchTest
    static final ArchRule rest_controllers_are_package_private = classes()
            .that().areAnnotatedWith(RestController.class)
            .and().resideInAPackage("..payments.adapters..")
            .should().notBePublic();

    @ArchTest
    static final ArchRule repository_adapters_are_package_private = classes()
            .that().implement(CardRepository.class)
            .and().resideInAPackage("..payments.adapters..")
            .should().notBePublic();

    @ArchTest
    static final ArchRule use_cases_are_implemented_by_services = classes()
            .that().resideInAPackage("..payments.application..")
            .and().haveSimpleNameEndingWith("Service")
            .should().implement(describe("a use case", (JavaClass type) -> type.getSimpleName().endsWith("UseCase")));

    @ArchTest
    static final ArchRule no_field_injection = noFields()
            .should().beAnnotatedWith(Autowired.class);

    @ArchTest
    static final ArchRule security_does_not_depend_on_persistence = noClasses()
            .that().resideInAPackage("..security..")
            .should().dependOnClassesThat().resideInAPackage("..payments.adapters.persistence..");

}
