/* (c) https://github.com/MontiCore/monticore */
package de.monticore.cdgen.cocos;

import de.monticore.cd4code._cocos.CD4CodeCoCoChecker;
import de.monticore.cd4code.cocos.CD4CodeCoCosDelegator;

public class CD2JavaGenCoCosDelegator extends CD4CodeCoCosDelegator {
  
  @Override
  protected void addCheckerForAllCoCos(CD4CodeCoCoChecker checker) {
    super.addCheckerForAllCoCos(checker);
    checker.addCoCo(new CDAssociationUniqueInHierarchy());
    checker.addCoCo(new CDNoAttributesInInterfaces());
    checker.addCoCo(new CDNoOutgoingAssocs4Interfaces());
    checker.addCoCo(new CDNoOutgoingAssocs4LibraryTypes());
    checker.addCoCo(new CDSingleClassInheritance());
    checker.addCoCo(new CDSuperclassAttributesAccessible4Builders());
  }
  
}
