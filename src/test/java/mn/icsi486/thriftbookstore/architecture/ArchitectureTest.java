package mn.icsi486.thriftbookstore.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "mn.icsi486.thriftbookstore", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule coreShouldNotDependOnUiOrInfrastructure = noClasses()
            .that().resideInAPackage("..core..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..ui..", "..infrastructure..");

    @ArchTest
    static final ArchRule uiShouldNotCallInfrastructureDirectly = noClasses()
            .that().resideInAPackage("..ui..")
            .should().dependOnClassesThat()
            .resideInAPackage("..infrastructure..");
}
