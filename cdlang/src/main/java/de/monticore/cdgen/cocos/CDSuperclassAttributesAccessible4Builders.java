/* (c) https://github.com/MontiCore/monticore */
package de.monticore.cdgen.cocos;

import de.monticore.cd._symboltable.CDSymbolTables;
import de.monticore.cdbasis._ast.ASTCDAttribute;
import de.monticore.cdbasis._ast.ASTCDClass;
import de.monticore.cdbasis._cocos.CDBasisASTCDClassCoCo;
import de.se_rwth.commons.StringTransformations;
import de.se_rwth.commons.logging.Log;

/**
 * Ensures that the builder generated for a subclass is able to initialize all attributes it
 * inherits.
 * <p>
 * A generated builder cannot access private attributes of its class' superclasses. Hence, if a
 * class has the {@code <<builder>>} stereotype, every (transitive) superclass must satisfy at least
 * one of the following conditions:
 * <ul>
 * <li>the superclass has the {@code <<builder>>} stereotype itself, or</li>
 * <li>every private attribute of the superclass has a public setter, i.e., a public method named
 * {@code set<AttributeName>} with at least one parameter declared in that superclass. The setter's
 * parameter types and return type are not checked, as the attribute value may be computed from
 * arbitrary parameters.</li>
 * </ul>
 * Only the {@code <<builder>>} stereotype of the class itself is considered. Classes extending more
 * than one class are skipped, as they are already reported by {@link CDSingleClassInheritance}.
 */
public class CDSuperclassAttributesAccessible4Builders implements CDBasisASTCDClassCoCo {
  
  public static final String ERROR_CODE = "0xCDCE8";
  public static final String ERROR_MESSAGE = ERROR_CODE
      + ": Class %s has a <<builder>> stereotype, but its superclass %s neither has a <<builder>> stereotype nor public setters for all of its private attributes.";
  
  protected static final String BUILDER_STEREOTYPE = "builder";
  
  @Override
  public void check(ASTCDClass node) {
    if (node.getSuperclassList().size() != 1 || !hasBuilderStereotype(node)) {
      return;
    }
    
    for (ASTCDClass superClass : CDSymbolTables.getTransitiveSuperClasses(node)) {
      if (!hasBuilderStereotype(superClass) && hasPrivateAttributeWithoutSetter(superClass)) {
        // Report only the nearest violating superclass to avoid duplicate errors for one class
        Log.error(String.format(ERROR_MESSAGE, node.getName(), superClass.getName()), node
            .get_SourcePositionStart(), node.get_SourcePositionEnd());
        return;
      }
    }
  }
  
  /**
   * @param cdClass the class to check
   * @return true, iff the class itself has the {@code <<builder>>} stereotype
   */
  protected boolean hasBuilderStereotype(ASTCDClass cdClass) {
    return cdClass.getModifier().isPresentStereotype() && cdClass.getModifier().getStereotype()
        .contains(BUILDER_STEREOTYPE);
  }
  
  /**
   * @param cdClass the class to check
   * @return true, iff the class declares a private attribute without a public setter
   */
  protected boolean hasPrivateAttributeWithoutSetter(ASTCDClass cdClass) {
    return cdClass.getCDAttributeList().stream().filter(a -> a.getModifier().isPrivate()).anyMatch(
        a -> !hasPublicSetter(cdClass, a));
  }
  
  /**
   * @param cdClass the class declaring the attribute
   * @param attribute the attribute to look up a setter for
   * @return true, iff the class declares a public method {@code set<AttributeName>} with at least
   * one parameter
   */
  protected boolean hasPublicSetter(ASTCDClass cdClass, ASTCDAttribute attribute) {
    String setterName = "set" + StringTransformations.capitalize(attribute.getName());
    return cdClass.getCDMethodList().stream().filter(m -> m.getModifier().isPublic()).filter(m -> m
        .getName().equals(setterName)).anyMatch(m -> !m.getCDParameterList().isEmpty());
  }
  
}
