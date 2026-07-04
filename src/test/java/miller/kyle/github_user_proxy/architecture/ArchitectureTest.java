package miller.kyle.github_user_proxy.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;
import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
        packages = "miller.kyle.github_user_proxy",
        importOptions = {ImportOption.DoNotIncludeTests.class, IgnoreAotTestClasses.class})
class ArchitectureTest {

    @ArchTest
    static final ArchRule onionArchitectureIsRespected = onionArchitecture()
            .domainModels("miller.kyle.github_user_proxy.domain.model..")
            .domainServices("miller.kyle.github_user_proxy.domain.service..")
            .applicationServices("miller.kyle.github_user_proxy.application..")
            .adapter("rest", "miller.kyle.github_user_proxy.adapter.rest..")
            .adapter("github", "miller.kyle.github_user_proxy.adapter.github..");

    @ArchTest
    static final ArchRule classesNamedControllerShouldResideInAdapterRestPackage = classes()
            .that().haveSimpleNameEndingWith("Controller")
            .should().resideInAPackage("..adapter.rest..");

    @ArchTest
    static final ArchRule classesNamedServiceShouldResideInApplicationPackage = classes()
            .that().haveSimpleNameEndingWith("Service")
            .should().resideInAPackage("..application..");

    @ArchTest
    static final ArchRule classesNamedExceptionShouldResideInDomainPackage = classes()
            .that().haveSimpleNameEndingWith("Exception")
            .should().resideInAPackage("..domain..");

    @ArchTest
    static final ArchRule noPackageCycles = slices()
            .matching("miller.kyle.github_user_proxy.(*)..").should().beFreeOfCycles();

    @ArchTest
    static final ArchRule noAccessToStandardStreams = NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS;

    @ArchTest
    static final ArchRule noGenericExceptionsThrown = NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;

    @ArchTest
    static final ArchRule noJavaUtilLogging = NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING;

    @ArchTest
    static final ArchRule noFieldInjection = NO_CLASSES_SHOULD_USE_FIELD_INJECTION;
}
