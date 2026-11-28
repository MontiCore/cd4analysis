/* (c) https://github.com/MontiCore/monticore */
package de.monticore.cdgen.cocos;

import de.monticore.cd4code._cocos.CD4CodeCoCoChecker;
import de.monticore.cd4code.cocos.AbstractJavaGenCoCoTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class CDSubclassBuilderPrivateAttributesTest extends AbstractJavaGenCoCoTest {
  
  @Override
  protected CD4CodeCoCoChecker createChecker() {
    CD4CodeCoCoChecker checker = new CD4CodeCoCoChecker();
    checker.addCoCo(new CDSubclassBuilderPrivateAttributesCoCo());
    return checker;
  }
  
  //-----------------------------------------valid tests----------------------------------------------------------------
  
  /**
   * Basic check to see if a basic builder class with a few attributes
   * without a superclass is being accepted by the coco
   *
   * @throws IOException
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
   * Checks the following:
   *
   * If a subclass has a builder stereotype the subclass needs the
   * have either the builder stereotype as well when all attributes
   * are private
   *
   * @throws IOException
   */
  @Test
  public void validClassBuilderTest() throws IOException {
    String model = """
            classdiagram Class {
              <<builder>> class A {
                private int oneA;
                private String twoA;
              }
              <<builder>> class B extends A
              {
                  public int oneB;
                  public String twoB;
              }
            }
        """;
    runTest(model, false);
  }
  
  /**
   * The CoCo should accept if a builder subclass has a superclass with no attributes
   * even if there is no builder stereotype since there are no private attributes
   *
   * @throws IOException
   */
  @Test
  public void validClassNoAttributesTest() throws IOException {
    String model = """
            classdiagram noAttributesClass {
              class A;
              <<builder>> class B extends A
              {
                  public int oneB;
                  public String twoB;
              }
            }
        """;
    runTest(model, false);
  }
  
  /**
   * Checks the following rule:
   * If a subclass has the builder stereotype, the superclass's
   * attributes need to be public when the superclass doesn't
   * have the builder stereotype
   *
   * @throws IOException
   */
  @Test
  public void validPublicAttributes() throws IOException {
    String model = """
        classdiagram ValidPublicAttributesClass {
         class A
         {
            public int oneA;
            public String twoA;
            public boolean threeA;
         }
         <<builder>> class B extends A
         {
            private int oneB;
            public String twoB;
         }
         <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * Checks if the builder-stereotype rule also applies transitivly
   * to all superclasses of a builder-stereotype subclass
   * -> CoCo should accept this
   *
   * @throws IOException
   */
  @Test
  public void validBuilderTest() throws IOException {
    String model = """
        classdiagram validBuilder {
         <<builder>> class A;
          <<builder>> class B extends A;
          <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * Checks if the CoCo accepts the following rule:
   * If a subclass has the builder stereotype all subclasses
   * also need the stereotype or all attributes or their setters
   * have to be public.
   * Here we use a builder stereotype and a superclass with all public
   * attributes or setters for private attributes
   *
   * @throws IOException
   */
  @Test
  public void validTestPublicAttributes() throws IOException {
    String model = """
        classdiagram publicAttributes {
          class A
          {
            public int one;
            public String two;
            public boolean three;
          }
          <<builder>> class B extends A;
          <<builder>> class C extends B;
        }""";
    runTest(model, false);
  }
  
  /**
   * Checks the following:
   * All attributes are private but all their setters are public
   * with the correct name and have atleast 1 parameter.
   * The return type does not matter
   *
   * -> CoCo should accept
   *
   * @throws IOException
   */
  @Test
  public void validPublicSetter() throws IOException {
    String model = """
            classdiagram publicSetter {
              class A {
                private int oneA;
                private String twoA;
                public boolean threeA;
        
                public void setOneA(int one);
                public void setTwoA(int two, boolean three);
              }
              <<builder>> class B extends A;
            }
        """;
    runTest(model, false);
  }
  
  /**
   * Checks the following:
   * All attributes are private and their setters are public
   * with the correct name, but the return type is wrong
   * -> CoCo should still not throw an exception
   *
   * @throws IOException
   */
  @Test
  public void validReturnTypePublicSetters() throws IOException {
    String model = """
            classdiagram validReturnTypePublicSetters {
              class A
              {
                private int oneB;
                private String twoB;
                private boolean threeB;
        
                public String setOneB(int oneB);
                public boolean setTwoB(String twoB);
                public int setThreeB(boolean threeB);
              }
              <<builder>> class B extends A;
            }
        """;
    runTest(model, false);
  }
  
  //----------------------------------------------invalid tests------------------------------------------------
  
  /**
   * Checks if the rules apply transitivly:
   * All of the superclasses need to either have the builder-stereotype or all attributes
   * need to be public or have public setters
   * -> since A violates this rule the CoCo should throw an exception
   *
   * @throws IOException
   */
  @Test
  public void invalidBuilderChainTest() throws IOException {
    String model = """
        classdiagram invalidBuilderChain {
          class A
          {
            private int oneA;
            public String twoA;
            private boolean threeA;
          }
          class B extends A;
          <<builder>> class C extends B;
        }""";
    runTest(model, true);
  }
  
  /**
   * Checks if the rules apply transitivly:
   * All of the superclasses need to either have the builder-stereotype or all attributes
   * need to be public or have public setters
   * -> since B violates this rule the CoCo should throw an exception
   *
   * @throws IOException
   */
  @Test
  public void invalidBuilderChain2Test() throws IOException {
    String model = """
        classdiagram invalidBuilderChain {
          class A;
          class B extends A
          {
            public boolean oneB;
            private String twoB;
          }
          <<builder>> class C extends B;
        }""";
    runTest(model, true);
  }
  
  /**
   * Checks the following rule:
   *
   * If all attributes are private and all their setters are as well,
   * the CoCo should throw an error regardless of the amount of parameters
   *
   * -> since here not all setters are public the CoCo should throw an exception
   *
   * @throws IOException
   */
  @Test
  public void invalidPrivateSetters() throws IOException {
    String model = """
            classdiagram invalidPrivateSetters {
              class A
              {
                private int oneB;
                private String twoB;
                private boolean threeB;
        
                public int setOneB(int oneB);
                protected String setTwoB(int twoB, boolean threeB);
                private boolean setThreeB();
              }
              <<builder>> class B extends A;
            }
        """;
    runTest(model, true);
  }
  
  /**
   * This test checks teh following rule:
   *
   * If the setter is public but there are no parameters,
   * the coco should throw an error.
   *
   * @throws IOException
   */
  @Test
  public void invalidPrivateSetterNoParameters() throws IOException {
    String model = """
            classdiagram invalidPrivateSetterNoParameters {
              class A
              {
                private int oneB;
                private boolean twoB;
        
                public int setOneB();
                public boolean setTwoB();
              }
              <<builder>> class B extends A;
            }
        """;
    runTest(model, true);
  }
  
}
