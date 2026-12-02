/* (c) https://github.com/MontiCore/monticore */
package de.monticore.cdgen.cocos;

import de.monticore.cd4code.CD4CodeMill;
import de.monticore.cd4code._cocos.CD4CodeCoCoChecker;
import de.monticore.cd4code.cocos.AbstractJavaGenCoCoTest;
import de.monticore.cdbasis._ast.ASTCDCompilationUnit;
import de.se_rwth.commons.logging.Finding;
import de.se_rwth.commons.logging.Log;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link CDSuperclassAttributesAccessible4Builders} (issue #121).
 */
public class CDSuperclassAttributesAccessible4BuildersTest extends AbstractJavaGenCoCoTest {
  
  @Override
  protected CD4CodeCoCoChecker createChecker() {
    CD4CodeCoCoChecker checker = new CD4CodeCoCoChecker();
    checker.addCoCo(new CDSuperclassAttributesAccessible4Builders());
    return checker;
  }
  
  /**
   * Checks the model and asserts that exactly the given errors are reported, in this order.
   *
   * @param model the class diagram
   * @param expectedErrors the expected error messages
   */
  protected void runTestForErrorMessages(String model, String... expectedErrors)
      throws IOException {
    Optional<ASTCDCompilationUnit> ast = CD4CodeMill.parser().parse_String(model);
    assertTrue(ast.isPresent(), "Failed to parse model: " + model);
    prepareST(ast.get());
    checker.checkAll(ast.get());
    
    List<String> actualErrors = Log.getFindings().stream().filter(Finding::isError).map(
        Finding::getMsg).toList();
    assertEquals(List.of(expectedErrors), actualErrors);
    Log.clearFindings();
  }
  
  /**
   * @return the expected error message for the given subclass and superclass
   */
  protected static String mkError(String subclass, String superclass) {
    return String.format(CDSuperclassAttributesAccessible4Builders.ERROR_MESSAGE, subclass,
        superclass);
  }
  
  // ---------------------------------------- valid tests ----------------------------------------
  
  /**
   * A builder class without a superclass may have private attributes.
   */
  @Test
  public void validSingleClassBuilderTest() throws IOException {
    String model = """
        classdiagram SingleClass {
          <<builder>> class A {
            private int x;
            private String y;
          }
        }""";
    runTest(model, false);
  }
  
  /**
   * The superclass has private attributes, but also the {@code <<builder>>} stereotype.
   */
  @Test
  public void validClassBuilderTest() throws IOException {
    String model = """
        classdiagram Class {
          <<builder>> class A {
            private int oneA;
            private String twoA;
          }
          <<builder>> class B extends A {
            public int oneB;
            public String twoB;
          }
        }""";
    runTest(model, false);
  }
  
  /**
   * A superclass without attributes needs no {@code <<builder>>} stereotype.
   */
  @Test
  public void validClassNoAttributesTest() throws IOException {
    String model = """
        classdiagram NoAttributesClass {
          class A;
          <<builder>> class B extends A {
            public int oneB;
            public String twoB;
          }
        }""";
    runTest(model, false);
  }
  
  /**
   * A superclass with only public attributes needs no {@code <<builder>>} stereotype. The private
   * attribute of the builder subclass B is irrelevant for C, as B has a builder itself.
   */
  @Test
  public void validPublicAttributes() throws IOException {
    String model = """
        classdiagram ValidPublicAttributesClass {
          class A {
            public int oneA;
            public String twoA;
            public boolean threeA;
          }
          <<builder>> class B extends A {
            private int oneB;
            public String twoB;
          }
          <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * All transitive superclasses have the {@code <<builder>>} stereotype.
   */
  @Test
  public void validBuilderTest() throws IOException {
    String model = """
        classdiagram ValidBuilder {
          <<builder>> class A;
          <<builder>> class B extends A;
          <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * An intermediate superclass without the {@code <<builder>>} stereotype is fine, as long as it
   * has no private attributes and the superclass with private attributes has a builder.
   */
  @Test
  public void validIntermediateClassWithoutBuilder() throws IOException {
    String model = """
        classdiagram IntermediateClassWithoutBuilder {
          <<builder>> class A {
            private int secretA;
          }
          class B extends A;
          <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * A superclass with a stereotype other than {@code <<builder>>} and no attributes must not be
   * reported, even if a nearer superclass with a builder has private attributes.
   */
  @Test
  public void validOtherStereotypeWithoutAttributes() throws IOException {
    String model = """
        classdiagram OtherStereotypeWithoutAttributes {
          <<other>> class A;
          <<builder>> class B extends A {
            private int oneB;
          }
          <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * The {@code <<builder>>} stereotype is recognized among other stereotypes.
   */
  @Test
  public void validBuilderAmongOtherStereotypes() throws IOException {
    String model = """
        classdiagram BuilderAmongOtherStereotypes {
          <<other, builder>> class A {
            private int oneA;
          }
          <<builder, other>> class B extends A;
        }""";
    runTest(model, false);
  }
  
  /**
   * Every private attribute has a public setter with at least one parameter. The types of the
   * parameters do not matter.
   */
  @Test
  public void validPublicSetter() throws IOException {
    String model = """
        classdiagram PublicSetter {
          class A {
            private int oneA;
            private String twoA;
            public boolean threeA;
        
            public void setOneA(int one);
            public void setTwoA(int two, boolean three);
          }
          <<builder>> class B extends A;
        }""";
    runTest(model, false);
  }
  
  /**
   * Every private attribute has a public setter. The return type of the setters does not matter.
   */
  @Test
  public void validReturnTypePublicSetters() throws IOException {
    String model = """
        classdiagram ValidReturnTypePublicSetters {
          class A {
            private int oneB;
            private String twoB;
            private boolean threeB;
        
            public String setOneB(int oneB);
            public boolean setTwoB(String twoB);
            public int setThreeB(boolean threeB);
          }
          <<builder>> class B extends A;
        }""";
    runTest(model, false);
  }
  
  // --------------------------------------- invalid tests ---------------------------------------
  
  /**
   * The direct superclass has private attributes without public setters and no builder.
   */
  @Test
  public void invalidDirectSuperclass() throws IOException {
    String model = """
        classdiagram InvalidDirectSuperclass {
          class A {
            private String name;
          }
          <<builder>> class B extends A;
        }""";
    runTestForErrorMessages(model, mkError("B", "A"));
  }
  
  /**
   * The rule applies transitively: A (the superclass of B) violates it.
   */
  @Test
  public void invalidBuilderChainTest() throws IOException {
    String model = """
        classdiagram InvalidBuilderChain {
          class A {
            private int oneA;
            public String twoA;
            private boolean threeA;
          }
          class B extends A;
          <<builder>> class C extends B;
        }""";
    runTestForErrorMessages(model, mkError("C", "A"));
  }
  
  /**
   * The rule applies transitively: B (the direct superclass) violates it. Only the nearest
   * violating
   * superclass is reported.
   */
  @Test
  public void invalidBuilderChain2Test() throws IOException {
    String model = """
        classdiagram InvalidBuilderChain2 {
          class A {
            private int oneA;
          }
          class B extends A {
            public boolean oneB;
            private String twoB;
          }
          <<builder>> class C extends B;
        }""";
    runTestForErrorMessages(model, mkError("C", "B"));
  }
  
  /**
   * A builder on an intermediate superclass does not make up for a missing builder further up in
   * the hierarchy. Both builder classes are reported.
   */
  @Test
  public void invalidBuilderOnIntermediateClassOnly() throws IOException {
    String model = """
        classdiagram InvalidBuilderOnIntermediateClassOnly {
          class A {
            private int oneA;
          }
          <<builder>> class B extends A {
            private int oneB;
          }
          <<builder>> class C extends B;
        }""";
    runTestForErrorMessages(model, mkError("B", "A"), mkError("C", "A"));
  }
  
  /**
   * A stereotype other than {@code <<builder>>} on the superclass does not count as a builder.
   */
  @Test
  public void invalidOtherStereotype() throws IOException {
    String model = """
        classdiagram InvalidOtherStereotype {
          <<noBuilder>> class A {
            private int oneA;
          }
          <<builder>> class B extends A;
        }""";
    runTestForErrorMessages(model, mkError("B", "A"));
  }
  
  /**
   * Setters that are not public do not count: twoB has a protected setter and threeB a private one.
   */
  @Test
  public void invalidPrivateSetters() throws IOException {
    String model = """
        classdiagram InvalidPrivateSetters {
          class A {
            private int oneB;
            private String twoB;
            private boolean threeB;
        
            public int setOneB(int oneB);
            protected String setTwoB(int twoB, boolean threeB);
            private boolean setThreeB(boolean threeB);
          }
          <<builder>> class B extends A;
        }""";
    runTestForErrorCode(model, CDSuperclassAttributesAccessible4Builders.ERROR_CODE);
  }
  
  /**
   * Public setters without parameters do not count.
   */
  @Test
  public void invalidSetterNoParameters() throws IOException {
    String model = """
        classdiagram InvalidSetterNoParameters {
          class A {
            private int oneB;
            private boolean twoB;
        
            public int setOneB();
            public boolean setTwoB();
          }
          <<builder>> class B extends A;
        }""";
    runTestForErrorCode(model, CDSuperclassAttributesAccessible4Builders.ERROR_CODE);
  }
  
}
