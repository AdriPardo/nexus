package com.nexus.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ModularMonolithArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.nexus");
    }

    @Test
    void domainDoesNotDependOnInfrastructureOrApi() {
        ArchRuleDefinition.noClasses()
            .that().resideInAnyPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..", "..api..")
            .check(classes);
    }

    @Test
    void applicationDoesNotDependOnApi() {
        ArchRuleDefinition.noClasses()
            .that().resideInAnyPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..api..")
            .check(classes);
    }

    @Test
    void modulesDoNotReachIntoOtherModulesInfrastructure() {
        ArchRuleDefinition.noClasses()
            .that().resideInAnyPackage("com.nexus.game..")
            .should().dependOnClassesThat().resideInAnyPackage("com.nexus.party.infrastructure..")
            .check(classes);

        ArchRuleDefinition.noClasses()
            .that().resideInAnyPackage("com.nexus.party..")
            .should().dependOnClassesThat().resideInAnyPackage("com.nexus.game.infrastructure..")
            .check(classes);
    }
}
